package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;

/**
 * Spring Data agrega por defecto un campo "_class" a cada documento que guarda.
 * Se quita para que los documentos queden iguales a los del script y a los de la version .NET.
 */
@Configuration
public class MongoConfig {

    public MongoConfig(MappingMongoConverter converter) {
        converter.setTypeMapper(new DefaultMongoTypeMapper(null));
    }
}
