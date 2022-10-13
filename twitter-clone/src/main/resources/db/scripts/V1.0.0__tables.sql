CREATE TABLE IF NOT EXISTS twitter.users(
user_id VARCHAR(36),
password VARCHAR(30) NOT NULL,
screen_name VARCHAR(15) UNIQUE,
role VARCHAR(10) NOT NULL,
bio_details VARCHAR(200) DEFAULT '',
profile_image VARCHAR(50),
PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS twitter.tweets(
tweet_id VARCHAR(36),
creation_time TIMESTAMP,
user_id VARCHAR(36) NOT NULL,
content VARCHAR(350) NOT NULL,
PRIMARY KEY (tweet_id),
FOREIGN KEY (user_id) REFERENCES twitter.users(user_id)
);

CREATE TABLE IF NOT EXISTS twitter.user_followers(
id VARCHAR(36) DEFAULT (UUID()),
user_id VARCHAR(36) NOT NULL,
followed_user_id  VARCHAR(36) NOT NULL,
PRIMARY KEY (id),
FOREIGN KEY (user_id) REFERENCES twitter.users(user_id),
FOREIGN KEY (followed_user_id) REFERENCES twitter.users(user_id)
);