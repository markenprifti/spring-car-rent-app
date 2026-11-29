# STAGE 1
# --- BUILD ---
# start from an official image that already has Maven 3.9 + Java 17 (JDK)
# "AS build" gives this stage a name, so stage 2 can copy files from it.
FROM maven:3.9-eclipse-temurin-17 AS build 

# set the working folder inside the container(created if missing).
WORKDIR /app

# copy only pom.xml first(the list of dependencies)
COPY pom.xml .

# download all dependencies listed in pom.xml
# -B = "batch mode": no interactive prompts, cleaner logs.
RUN mvn dependency:go-offline -B

# now copy the source code(it comes after deps, this change often)
COPY src ./src

# compile and package the app into target/demo-0.0.1-SNAPSHOT.war
# -DskipTests = do not run tests during the image build(faster)
RUN mvn package -DskipTests -B

# STAGE 2
# --- RUN ---
# start again from a new, lighter image: only the java 17 runtime
# everything from stage 1 is left behind
FROM eclipse-temurin:17-jre

# working folder inside the final container
WORKDIR /app

# take the built .war from the "build" stage and copy it here as app.war
COPY --from=build /app/target/demo-0.0.1-SNAPSHOT.war app.war

# tells readers the app listens on port 8080
EXPOSE 8080

# the command executed when the container starts: run the app with java
ENTRYPOINT ["java", "-jar", "app.war"]