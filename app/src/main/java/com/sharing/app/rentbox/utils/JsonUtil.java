package com.sharing.app.rentbox.utils;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Administrator on 2017/3/29 0029.
 */
public class JsonUtil {
    private static ObjectMapper mapper;

    public static ObjectMapper getMapper() {
        if(mapper == null){
            mapper = new ObjectMapper();
            //忽略单引号
            mapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
            //该特性决定parser是否允许JSON整数以多个0开始(比如，如果000001赋值给json某变量，
            mapper.configure(JsonParser.Feature.ALLOW_NUMERIC_LEADING_ZEROS, true);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            //mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        }
        return mapper;
    }

    public static String toJson(Object obj){
        String json = null;
        try {
            json = getMapper().writeValueAsString(obj);

        }  catch (Exception e){
            e.printStackTrace();
        }
        return json;
    }

    public static <T> T toObject(String json, Class<T> clazz) {
        if(json == null){
            return null;
        }

        try {
            T t = getMapper().readValue(json, clazz);
            return t;
        } catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    public static <T> List<T> toList(String json, Class<T> clazz) {
        try {
            JavaType javaType = getCollectionType(ArrayList.class, clazz);
            List<T> list = getMapper().readValue(json, javaType);
            return list;
        } catch (JsonParseException e) {
            e.printStackTrace();
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取泛型的Collection Type
     * @param collectionClass 泛型的Collection
     * @param elementClasses 元素类
     * @return JavaType Java类型
     * @since 1.0
     */
    public static JavaType getCollectionType(Class<?> collectionClass, Class<?>... elementClasses) {
        return getMapper().getTypeFactory().constructParametricType(collectionClass, elementClasses);
    }


}
