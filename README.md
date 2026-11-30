# Car Rental App

## Description
A web application for renting cars, built with Spring Boot, Thymeleaf and MySQL. Visitors browse the available cars, registered users book them for specific dates, and an administrator manages the listings.

I built it in 2022 as the final project of a Java developer course.

## Features

**Visitor**
- Browse the cars in a paginated list
- View the details of each car

**User**
- Book a car for a range of dates and see the total price before confirming
- Booking is refused when the car is already reserved on those dates
- See all personal reservations with their status: not yet consumed, active or consumed

**Admin**
- See all car listings
- Add a new car with a photo

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 11 (runs on Java 17 in Docker) |
| Backend | Spring Boot 2.7, Spring MVC, Spring Security, Spring Data JPA |
| Frontend | Thymeleaf, Bootstrap 4 |
| Database | MySQL 8 |
| Build and run | Maven, Docker, Docker Compose |

## Instructions

Clone the repository first:

```bash
git clone https://github.com/markenprifti/spring-car-rent-app.git
cd spring-car-rent-app
```

Then choose one of the two options below. Both need port 8080 free, and three demo cars are added automatically on the first start.

### Option 1: With Docker

You only need [Docker](https://www.docker.com/products/docker-desktop/). Java, Maven and MySQL run inside containers. Port 3306 must also be free.

1. Create your `.env` file and set a database password in it:
   ```bash
   cp .env.example .env
   ```
2. Build and start the application:
   ```bash
   docker compose up --build -d
   ```
3. Open http://localhost:8080

Useful commands:

| Command | What it does |
|---|---|
| `docker compose ps` | Shows the status of the containers |
| `docker compose logs -f app` | Follows the application log |
| `docker compose up --build -d` | Rebuilds and restarts after a code change |
| `docker compose down` | Stops everything, keeps the database and photos |
| `docker compose down -v` | Stops everything and **deletes** the database and photos |

The database password is set only on the first start. If you change it in `.env` later, run `docker compose down -v` first, which deletes the data.

### Option 2: Without Docker

You need Java and MySQL. Maven is not required, because the project includes the Maven Wrapper.

1. Check whether Java is installed:
   ```bash
   java -version
   ```
   - If it shows version 11 or 17, continue to the next step.
   - If Java is missing or is another version, install [JDK 17](https://adoptium.net/temurin/releases/?version=17). On Windows, enable **Set JAVA_HOME variable** in the installer, then open a new terminal.
2. Install [MySQL 8](https://dev.mysql.com/downloads/mysql/) if you do not have it, and make sure it is running on port 3306.
3. Connect to MySQL as `root` and create the database:
   ```sql
   CREATE DATABASE `final-project`;
   ```
4. Start the application, using your MySQL `root` password.

   Windows (PowerShell):
   ```powershell
   $env:WorkBenchPassword="your_mysql_password"
   .\mvnw.cmd spring-boot:run
   ```
   macOS / Linux:
   ```bash
   export WorkBenchPassword="your_mysql_password"
   sh mvnw spring-boot:run
   ```
5. Open http://localhost:8080

To stop the application, press `Ctrl + C`.

## Demo accounts

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin` |
| User | `user` | `user` |

These accounts are for local demo use only.

## Pages

| URL | Access | Description |
|---|---|---|
| `/` | Everyone | Home page (admins are redirected to `/admin`) |
| `/cars` | Everyone | List of cars, 5 per page |
| `/cars/{id}` | Everyone | Car details and booking form |
| `/contact` | Everyone | Contact page |
| `/login` | Everyone | Login form |
| `/user/reserve` | User | Books a car (POST) and lists the user's reservations (GET) |
| `/admin` | Admin | All car listings |
| `/admin/register-car` | Admin | Form to add a new car |

## Architecture

```mermaid
flowchart LR
  Browser["Browser<br/>localhost:8080"]
  Uploads[("Car photos<br/>uploads volume")]

  subgraph App["Spring Boot app (carrent-app)"]
    Security["Spring Security"]
    Controllers["Controllers"]
    Views["Thymeleaf pages"]
    Services["Services"]
    Repositories["JPA repositories"]
  end

  subgraph Database["Database (carrent-mysql)"]
    DB[("MySQL 8")]
  end

  Browser -- "HTTP request" --> Security
  Security -- "Allowed requests" --> Controllers
  Controllers --> Services
  Services --> Repositories
  Repositories <--> DB
  Services -- "Save photos" --> Uploads
  Controllers -- "Page data" --> Views
  Views -- "HTML" --> Browser
```

The code is in `src/main/java/com/finalexample/demo`. Each layer has its own package and its own job:

- **Security** (`configuration`): checks who can open each page before the request reaches a controller. The rules are in one place instead of being repeated in every controller.
- **Controllers** (`controller`): receive the request, call a service and choose which page to show. They contain no business logic.
- **Services** (`service`): contain the business logic, such as checking for overlapping reservations, calculating prices and saving photos.
- **Repositories** (`repository`): read and write the database with Spring Data JPA.
- **Requests and responses** (`model/request`, `model/response`): carry data to and from the pages, so the pages do not depend on the database entities.

**Photos** are stored as files, and the database keeps only the file name. Each listing has its own folder, so two listings can use the same file name.

**Docker Compose** runs the application and MySQL in separate containers. The application starts only after MySQL is ready to accept connections. The database and the photos are in named volumes, so they survive when the containers are removed.

## How booking works

1. A logged-in user chooses a start date and an end date. The page shows the total price right away.
2. The server looks for an existing reservation of the same car that overlaps these dates:
   ```
   existing start <= new end   AND   existing end >= new start
   ```
   If there is one, the booking is refused.
3. The server calculates the total price again, using the price stored in the database instead of the one shown on the page:
   ```
   total price = price per day x number of days
   ```
   Both the first and the last day are counted.
4. The reservation is saved with the username, car, dates and total price.

The status is not stored. It is calculated from the dates whenever the reservations are shown:

| Status | When |
|---|---|
| `NOT YET CONSUMED` | The start date is in the future |
| `ACTIVE` | Today is between the start and end date, both included |
| `CONSUMED` | The end date has passed |

## Data model

| Entity | Contains |
|---|---|
| `Car` | Brand, model, year, fuel type, power |
| `CarListing` | Title, description, price per day, photo name and one `Car` |
| `Reservation` | Username, dates, total price and the id of the `CarListing` |

## Author

Marken Prifti – [GitHub](https://github.com/markenprifti)
