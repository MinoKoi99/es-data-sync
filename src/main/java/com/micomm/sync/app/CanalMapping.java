package com.micomm.sync.app;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface CanalMapping {

    /**
     * 数据库
     */
    String database();

    /**
     * 表
     */
    String table();

}

