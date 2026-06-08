package com.akshay.product.repositories.projections;

public interface ProductProjection {
    String getTitle();
    String getDescription();

//    why no setter methods?
    // - bcz projections are read-only interfaces that are used to retrieve specific data from the database. They are not meant to be modified or updated directly. The purpose of a projection is to provide a simplified view of the data, often for performance reasons, by selecting only the necessary fields. Since projections are not entities and do not represent a complete object, they do not have setter methods to modify their state. Instead,
    // they are typically used in query results where the data is retrieved and displayed without the need for modification.

    //why no attributes like id, price, category etc.?
    // - bcz projections are designed to retrieve only specific fields from the database, and they do not need to include all the attributes of the entity. In this case, the ProductProjection interface
    // is focused on retrieving only the title and description of a product, which may be sufficient for certain use cases, such as displaying a list of products with their titles and descriptions. Including additional attributes like id, price, category, etc., would not be necessary if they are not required for the specific query or use case that the projection is intended to serve. By keeping the projection focused on only the relevant fields, it can improve performance and reduce unnecessary data retrieval from the database.

    //why not use DTO instead of projection?
    // - bcz projections are more efficient than DTOs (Data Transfer Objects) when it
//    comes to retrieving data from the database. Projections allow you to select only the specific fields you need, which can reduce the amount of data transferred and improve performance. DTOs, on the other hand, typically require mapping between the entity and the DTO, which can add overhead and complexity to the code. Additionally, projections are often used in Spring Data JPA to directly map query results to interfaces, while DTOs may require additional configuration and mapping logic. Therefore, using projections can be a more straightforward and efficient approach for certain use cases where you only need a subset of the entity's attributes.

    //why not use entity instead of projection?
    // - bcz using an entity to retrieve data from the database can be less efficient than using a projection, especially when you only need a subset of the entity's attributes. When you retrieve an entity, you typically retrieve all of its attributes, which can result in unnecessary data being transferred from the database, especially if the entity has a large number of attributes. This can lead to performance issues, especially if you are retrieving a large number of entities. On the other hand, using a projection allows you to select only the specific fields you need, which can reduce the amount of data transferred and

    //why no constructor in projection?
    // - bcz projections in Spring Data JPA are typically defined as interfaces, and they do not require a constructor. The projection interface is used to define the structure of the data that will be retrieved from the database, and Spring Data JPA will automatically generate the implementation of the projection at runtime. Since the projection is an interface, it does not have a constructor, and you do not need to create an instance of the projection directly. Instead, you can use the projection in your repository methods to specify the fields you want to retrieve, and Spring Data JPA will handle the instantiation and population of the projection with the data from the database. This allows for a more flexible and efficient way to retrieve specific data without the need for additional boilerplate code to create and manage DTOs or entities.


}
