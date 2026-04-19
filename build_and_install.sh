#!/bin/bash

export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64/

./gradlew ':spotlessApply'
./gradlew build
EXIT_STATUS=$?
./gradlew --stop

if [ "$EXIT_STATUS" -ne "0" ]; then
	exit 1
fi

echo "-------- Installing plugin --------"
sudo cp build/libs/omegat-dltranslator-multi-0.0.1.jar /opt/omegat/plugins/

