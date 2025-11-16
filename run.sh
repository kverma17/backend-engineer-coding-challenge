#!/usr/bin/env sh

# This file will be included as a Docker ENTRYPOINT in our automated testing evironment. 

set -e

# Function to download Maven if not present
setup_maven() {
    MAVEN_VERSION="3.9.6"
    MAVEN_HOME="${HOME}/.m2/apache-maven-${MAVEN_VERSION}"
    
    if [ ! -d "$MAVEN_HOME" ]; then
        echo "Downloading Maven ${MAVEN_VERSION}..."
        mkdir -p "${HOME}/.m2"
        cd "${HOME}/.m2"
        curl -sL "https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz" | tar xz
        cd -
    fi
    
    export PATH="$MAVEN_HOME/bin:$PATH"
}

# Setup Maven
setup_maven

# Build the application
echo "Building the application..."
mvn clean package -DskipTests

# Run the application
echo "Starting the application..."
java -jar target/room-allocation-1.0.0.jar --server.port=8080
