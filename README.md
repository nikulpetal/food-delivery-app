# Food Delivery Application (JV-EC-002, DAS-JV-002)
Java 17, Spring Boot 3.3.5, JPA, Spring Security, Thymeleaf, Bootstrap 5, MySQL 8.

## Setup
1. Install JDK 17, MySQL 8 and IntelliJ IDEA (or Maven).
2. Create `application-local.properties` next to pom.xml (it is git-ignored):
```
spring.datasource.username=Nikul_user
spring.datasource.password=your_password_here
```
3. Run `mvn spring-boot:run` or run `FoodDeliveryApplication`.
4. Open http://localhost:8082

The database, tables and sample data are created automatically.

## Optional database import
Before the first run: `mysql -u root -p < database.sql` (or run it in MySQL Workbench).

## Demo logins
- Admin: admin / admin123
- Customer: user / user123

These are for local demo use only.
