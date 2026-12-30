#!/bin/sh

set -e

case $(uname) in
Darwin)
    if [ -d /Library/Java/JavaVirtualMachines/jdk-21-azul-zulu.jdk/Contents/Home ]; then
        export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21-azul-zulu.jdk/Contents/Home
    elif [ -d ~/Library/Java/JavaVirtualMachines/azul-21.0.2/Contents/Home ]; then
        export JAVA_HOME=~/Library/Java/JavaVirtualMachines/azul-21.0.2/Contents/Home
    elif [ -d /Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home ]; then
        export JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home
    else
        echo "not supported version for java"
        exit
    fi
    echo "java-home: $JAVA_HOME"
    ;;
*)
    echo "not supported platform for java"
    exit
    ;;
esac


case $1 in
  release)
    if [ -z "$2" ] && [ -z "$3" ]; then
      echo "Provide release version and next version"
      exit
    fi
    echo "build version ($2) and next version ($3)"
    rm -f atlassian-ide-plugin.xml
    rm -f pom.xml.releaseBackup
    rm -f release.properties
    rm -f */pom.xml.releaseBackup
    rm -f svnmerge-commit-message.txt
    echo git branch "release/$2"
    git branch "release/$2"
    git checkout "release/$2"
    echo mvn clean release:prepare \\
    echo -DautoVersionSubmodules \\
    echo -DreleaseVersion=$2 -DdevelopmentVersion=$3-SNAPSHOT -Dtag=vdosis-sync-$2
    mvn clean release:prepare \
      -DautoVersionSubmodules \
      -DreleaseVersion=$2 -DdevelopmentVersion=$3-SNAPSHOT -Dtag=vdosis-sync-$2
    rm -f pom.xml.releaseBackup */pom.xml.releaseBackup release.properties
    ;;
install)
    mvn -Dmaven.test.skip=true clean install
    ;;
skip-test)
    mvn -Dmaven.test.skip=true clean package
    ;;
it)
    ( mvn test -Dtest=*TestIT -Dsurefire.failIfNoSpecifiedTests=false && \
            mvn test -Dtest=*TestITslow -Dsurefire.failIfNoSpecifiedTests=false ) || exit 1
    ;;
*)
    mvn clean package
    ;;
esac

