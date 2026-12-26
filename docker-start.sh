#!/bin/sh
#
# stop all dockers
docker-compose -f ./_docker/application/docker-compose.yml stop
sh build.sh
case $1 in
    stop)
        exit
        ;;
    tst)
        docker-compose -f ./_docker/application/docker-compose.yml up \
            --scale engine-under-test=1 --scale dropunit-simulator=0
        ;;
    sim)
        docker-compose -f ./_docker/application/docker-compose.yml up \
            --scale engine-under-test=0 --scale dropunit-simulator=1
        ;;
    it)
        rm -rf drop-unit-simulator/logs/*
        rm -rf logs/*
        rm -rf engine-under-test/logs/*
        docker-compose -f ./_docker/application/docker-compose.yml up -d --build\
            --scale engine-under-test=1 --scale dropunit-simulator=1
        sleep 3
        sh build.sh it
        docker-compose -f ./_docker/application/docker-compose.yml stop
        ;;
    *)
        echo "usage docker-start [tst|sim|it]"
        echo "use:"
        echo "'tst' for starting the application under test"
        echo "'sim' for starting the simulator application"
        echo "'it' for starting the application under test and simulator"
        echo "      application plus executing integration tests"
        ;;
esac
