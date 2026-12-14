# Wiki Application (BIT235 Assessment 2 - Part B)

Name: Zijian Zheng
Student ID: 1580881

A Spring Boot + Thymeleaf wiki application with public article pages and a
session protected admin console.

## How to run

Requirements: Java 21 (JDK) and Maven, or use the included Maven wrapper.

```
mvnw.cmd spring-boot:run        # Windows
./mvnw spring-boot:run          # macOS / Linux
```

or build the jar first:

```
mvnw.cmd clean package
java -jar target/wiki-app-0.0.1-SNAPSHOT.jar
```

Then open http://localhost:8080

## Login

The database is created and filled the first time the application starts, so
there is nothing to configure.

| Account | Username | Password |
|---------|----------|----------|
| Test record for marking | 1 | 1 |
| Personal account | zijian | 123 |

Both passwords are stored as PBKDF2 hashes, not as plain text.

## Database

H2 in file mode. The file is written to `./data/wiki.mv.db` and is created
automatically, so no database setup is needed before running the project.
Delete the `data` folder to start again from the sample content.

## Structure

```
src/main/java/com/zijian/wiki
    controller   LoginController, PublicController, ArticleController, AdminController
    service      AdminService, ArticleService, CategoryService, PasswordService
    repository   AdminRepository, ArticleRepository, CategoryRepository
    model        Admin, Article, Category
    config       AdminAuthInterceptor, WebConfig, GlobalModelAttributes, DataInitializer
src/main/resources
    templates    home, articles, article, categories, category, login, register, admin/*
    static       css/style.css, js/validation.js, images/logo.svg
src/test/java     PasswordServiceTest, AdminServiceTest, ArticleServiceTest
```

Run the tests with `mvnw.cmd test` (15 JUnit tests).
