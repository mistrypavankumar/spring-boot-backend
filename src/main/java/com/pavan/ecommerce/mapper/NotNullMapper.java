package com.pavan.ecommerce.mapper;

import java.util.function.Consumer;

public class NotNullMapper {
    public static  <T> void setIfNotNull(T value, Consumer<T> setter){
        if(value != null){
            setter.accept(value);
        }
    }
}
