package com.hysteria.practice.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import lombok.Getter;

import java.util.Collections;
import java.util.Objects;

/**
 * @author xPolinomias
 * @project HyPractice-main
 * @date 1/28/2023
 */

@Getter
public class MongoConnection {

    private MongoClient mongoClient;
    private MongoDatabase mongoDatabase;

    public MongoConnection(String uri) {
        try {
            ConnectionString connectionString = new ConnectionString(uri);
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(connectionString)
                    .build();

            this.mongoClient = MongoClients.create(settings);
            this.mongoDatabase = this.mongoClient.getDatabase(Objects.requireNonNull(connectionString.getDatabase()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public MongoConnection(String host, int port, String database) {
        try {
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyToClusterSettings(builder -> builder.hosts(
                            Collections.singletonList(new ServerAddress(host, port))))
                    .build();

            this.mongoClient = MongoClients.create(settings);
            this.mongoDatabase = this.mongoClient.getDatabase(database);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public MongoConnection(String host, int port, String username, String password, String database) {
        try {
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyToClusterSettings(builder -> builder.hosts(
                            Collections.singletonList(new ServerAddress(host, port))))
                    .credential(MongoCredential.createCredential(username, database, password.toCharArray()))
                    .build();

            this.mongoClient = MongoClients.create(settings);
            this.mongoDatabase = this.mongoClient.getDatabase(database);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
