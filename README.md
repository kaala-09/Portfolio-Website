# Portfolio Management System

A modern personal portfolio website built with Java Spring Boot, Spring MVC, Spring Security, Thymeleaf, MySQL, Bootstrap 5, HTML, CSS, and JavaScript.

## Features
- Responsive single-page portfolio
- Admin authentication and protected dashboard
- CRUD for projects, experience, skills, education, certificates, profile, about, and resume
- Contact form and message storage
- File upload for profile image, project images, and resume PDF
- Dark/light-inspired modern UI with animations

## Run Locally
1. Ensure Java 17 and Maven are installed.
2. Configure MySQL or use H2 (default in application.properties).
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Open http://localhost:8080 (default)

If you need to run on a different port (example: 8081), start with:
```bash
mvn -Dspring-boot.run.arguments=--server.port=8081 spring-boot:run
```
Then open http://localhost:8081

## Default Admin Credentials
- Username: admin
- Password: admin123
