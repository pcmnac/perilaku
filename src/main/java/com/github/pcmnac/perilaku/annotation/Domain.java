package com.github.pcmnac.perilaku.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a field of a behavior implementation that receives the domain object. The field may have
 * any visibility and need not be final. Prefer taking the domain object in the constructor when you
 * want immutable behaviors.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Domain {}
