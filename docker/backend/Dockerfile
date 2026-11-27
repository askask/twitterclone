FROM sapmachine:25-jdk-headless AS build

ENV HOME=/opt/backend
WORKDIR $HOME
RUN mkdir -p $HOME

ADD gradlew $HOME
ADD gradle/wrapper $HOME/gradle/wrapper
ADD build.gradle $HOME
ADD settings.gradle $HOME
RUN /opt/backend/gradlew dependencies --no-daemon

COPY . $HOME
RUN /opt/backend/gradlew clean build --no-daemon -x test


FROM sapmachine:25-jre-headless

COPY --from=build /opt/backend/build/libs/*.jar /opt/backend.jar
CMD ["java", "-jar", "/opt/backend.jar"]