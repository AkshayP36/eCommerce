package com.akshay.product.services.auth;

import com.akshay.product.clients.KafkaProducerClient;
import com.akshay.product.dtos.emails.EmailRequestDto;
import com.akshay.product.model.auth.UserSession;
import com.akshay.product.model.baseModel.State;
import com.akshay.product.repositories.auth.UserSessionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import org.antlr.v4.runtime.misc.Pair;
import com.akshay.product.exceptions.UserExceptions;
import com.akshay.product.model.user.Role;
import com.akshay.product.model.user.User;
import com.akshay.product.repositories.user.RoleRepository;
import com.akshay.product.repositories.auth.AuthRepository;
import com.akshay.product.services.cache.CacheService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

@Service
public class AuthServiceDB implements AuthService {

    private AuthRepository authRepository;
    private CacheService cacheService;
    private RoleRepository roleRepository;
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserSessionRepository userSessionRepository;
    private SecretKey secretKey;
    private KafkaProducerClient kafkaProducerClient;
    private ObjectMapper objectMapper;


    public AuthServiceDB(AuthRepository authRepository,
                         RoleRepository roleRepository,
                         CacheService cacheService,
                         BCryptPasswordEncoder bCryptPasswordEncoder,
                         UserSessionRepository userSessionRepository,
                         SecretKey secretKey,
                         KafkaProducerClient kafkaProducerCLient,
                         ObjectMapper objectMapper) {
        this.authRepository = authRepository;
        this.cacheService = cacheService;
        this.roleRepository = roleRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.userSessionRepository = userSessionRepository;
        this.secretKey = secretKey;
        this.kafkaProducerClient = kafkaProducerCLient;
        this.objectMapper = objectMapper;
    }

    @Override
    public User signup(String name, String email, String password) throws UserExceptions{
        Optional<User> userCheck = authRepository.findByEmail(email);
        if(userCheck.isPresent()){
            throw new UserExceptions("Email already exists. Please use different email id");
        }
        User newuser = new User();
        newuser.setName(name);
        newuser.setEmail(email);
//        newuser.setPassword(password);
        newuser.setPassword(bCryptPasswordEncoder.encode(password));

        Role role = null;
        Optional<Role> roleCheck = roleRepository.findByValue("NON_ADMIN");
        if(roleCheck.isEmpty()){
            role = new Role();
            role.setValue("NON_ADMION");
            roleRepository.save(role);
        }else{
            role = roleCheck.get();
        }
        List<Role> roles = new ArrayList<>();
        roles.add(role);
        newuser.setRoles(roles);

        newuser.setState(State.ACTIVE);

        User newlyCreatedUser = authRepository.save(newuser);

        //Put message into Kafka
        EmailRequestDto emailRequestDto = new EmailRequestDto();
        emailRequestDto.setTo(email);
        emailRequestDto.setSubject("Welcome to E-Commerce Application");
        emailRequestDto.setBody("Enjoy a online shopping experiance!");
        try{
            String message = objectMapper.writeValueAsString(emailRequestDto);
            kafkaProducerClient.sendMessage("signup", message);
        }catch(JsonProcessingException exception){
            throw new RuntimeException("Something went wrong!");
        }


        return newlyCreatedUser;
    }

    @Override
    public Pair<User,String> login(String email, String password) throws UserExceptions{
        Optional<User> userCheck = authRepository.findByEmail(email);
        if(userCheck.isEmpty() || userCheck.get().getState().equals(State.DELETED)){
            throw new UserExceptions("Email or password incorrect!!");
        }
        //check password
        User user = userCheck.get();
//        if(!user.getPassword().equals(password)){
        if(!bCryptPasswordEncoder.matches(password, user.getPassword())){
            throw new UserExceptions("Password not matched!");
        }

        //token generation from jwt. JWT Token = HEADER.PAYLOAD.SIGNATURE
        //Step1: Generating payload
        Map<String, Object> claims = new HashMap<>();
        claims.put("user_id", user.getId());
        List<String> permissions = new ArrayList<>();
        for(Role role: user.getRoles()){
            permissions.add(role.getValue());
        }
        claims.put("access", permissions);
        Long currentTime = System.currentTimeMillis();
        claims.put("iat", currentTime); //iat is starting time
        claims.put("exp", currentTime+100000);
        //Step2: Generating Signature
//        MacAlgorithm macAlgorithm = Jwts.SIG.HS256;
//        SecretKey secretKey = macAlgorithm.key().build();
        //Step3: combine header + payload + signature
        String token = Jwts.builder().claims(claims).signWith(secretKey).compact();


        UserSession userSession = new UserSession();
        userSession.setToken(token);
        userSession.setUser(user);
        userSession.setState(State.ACTIVE);
        userSessionRepository.save(userSession);

        return new Pair<>(user,token);
    }


    public Boolean validationToken(String inputToken){
        Optional<UserSession> userSession = userSessionRepository.findByToken(inputToken);
        if(userSession.isEmpty()){
            return false;
        }
        UserSession session = userSession.get();
        JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
        Claims claims = jwtParser.parseSignedClaims(inputToken).getPayload();
        Long expiryTime =(Long) claims.get("exp");
        Long currentTime = System.currentTimeMillis();
        System.out.println("Exp Time = " + expiryTime);
        System.out.println("Current Time = "+ currentTime);
        if(currentTime>expiryTime){
            //Session is expired now
//            session.setState(State.DELETED);
//            userSessionRepository.save(session); //Need to use this code to modify code for Spring Batch
            userSessionRepository.deleteById(userSession.get().getId());
            return false;
        }

        return true;
    }
}
