#!/bin/bash

BOOTSTRAP="${KAFKA_BOOTSTRAP:-kafka:9092}"
TOPIC="${KAFKA_SCORE_TOPIC:-game.score.events}"

echo "Creating topic ${TOPIC} on ${BOOTSTRAP}..."
/opt/kafka/bin/kafka-topics.sh --bootstrap-server "${BOOTSTRAP}" --create --if-not-exists --topic "${TOPIC}" --partitions 12 --replication-factor 1

echo "Topics ready:"
/opt/kafka/bin/kafka-topics.sh --bootstrap-server "${BOOTSTRAP}" --list
