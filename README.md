# Product Application Setup

## What this project needs
- **JDK 17** for the Maven build, as configured in `pom.xml`
- **Maven Wrapper** (`./mvnw`) for building and running
- A running **MySQL** instance if you want to start the app with the default `src/main/resources/application.properties`

## Quick start from terminal

```bash
cd "/Users/akshaypatil/Documents/SpringBootProjects/product"
./mvnw test
./mvnw spring-boot:run
```

## If IntelliJ shows `NoClassDefFoundError: org/springframework/boot/SpringApplication`
That usually means IntelliJ is running the class with the wrong classpath.

### Fix in IntelliJ IDEA
1. Open the project by selecting the `pom.xml` file.
2. Click **Reload All Maven Projects**.
3. Set the **Project SDK** to **JDK 17**.
4. Make sure the run configuration is using the **module classpath that includes Maven dependencies**.
5. Prefer running the app as a **Spring Boot** run configuration, or use Maven:
   - **Run** → **Edit Configurations** → add a **Maven** configuration
   - Command: `spring-boot:run`

## Test profile
The test suite uses an in-memory H2 database, so `./mvnw test` should work without a local MySQL server.

## Application entry point
The main class is `src/main/java/com/akshay/product/ProductApplication.java`.

