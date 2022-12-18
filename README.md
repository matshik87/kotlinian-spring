# Async project
* _async producer_
* _async consumer_
* _async model_

## Prerequisites
- **$KAFKA_HOME** points to kafka directory of your machine
- **IMAGES_DIR** environment variable with path to images
### start zookeeper
zookeeper-server-start.sh $KAFKA_HOME/config/zookeeper.properties
### start kafka
kafka-server-start.sh $KAFKA_HOME/config/server.properties

### create topic
kafka-topics.sh --create --bootstrap-server localhost:9092 --topic asyncRequests --partitions 10 --replication-factor 1  
kafka-topics.sh --create --bootstrap-server localhost:9092 --topic syncReplies --partitions 10 --replication-factor 1
  
### listen to replies
kafka-console-consumer.sh --topic syncReplies --from-beginning --bootstrap-server localhost:9092