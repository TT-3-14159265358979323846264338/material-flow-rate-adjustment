package com.example.material_flow_rate_adjustment.commontest;

import java.lang.reflect.Field;
import java.util.function.Function;

import jakarta.persistence.Embedded;

import org.springframework.beans.BeanUtils;
import org.springframework.util.ReflectionUtils;

public class FieldUtils {
	public record TargetField(Object target, Field field) {}
	
	public static void setValue(Object target, String variableName, Function<Object, Object> valueMethod) throws Exception{
		TargetField targetField = findField(target, variableName);
		setValue(targetField, variableName, valueMethod);
	}
	
	public static void setValue(TargetField targetField, String variableName, Function<Object, Object> valueMethod) throws Exception{
		BeanUtils.getPropertyDescriptor(targetField.target.getClass(), variableName)
				.getWriteMethod()
				.invoke(targetField.target, valueMethod.apply(getValue(targetField, variableName)));
	}
	
	public static Object getValue(Object target, String variableName) throws Exception{
		TargetField targetField = findField(target, variableName);
		return getValue(targetField, variableName);
	}
	
	public static Object getValue(TargetField targetField, String variableName) throws Exception{
		return BeanUtils.getPropertyDescriptor(targetField.target.getClass(), variableName)
				.getReadMethod()
				.invoke(targetField.target);
	}
	
	public static TargetField findField(Object target, String variableName) throws Exception {
		TargetField targetField = findSuperField(target, variableName);
		if(targetField == null) {
			throw new NoSuchFieldException(variableName + " フィールドが見つかりませんでした");
		}
		return targetField;
	}
	
	static TargetField findSuperField(Object target, String variableName) throws Exception {
		Field field = ReflectionUtils.findField(target.getClass(), variableName);
		if (field != null) {
			field.setAccessible(true);
			return new TargetField(target, field);
		}
		return findEmbeddedField(target, variableName);
	}
	
	static TargetField findEmbeddedField(Object target, String variableName) throws Exception{
		Class<?> current = target.getClass();
		while (current != null) {
			for (Field field : current.getDeclaredFields()) {
				if(!field.isAnnotationPresent(Embedded.class)) {
					continue;
				}
				field.setAccessible(true);
				TargetField newTarget = findSuperField(field.get(target), variableName);
				if(newTarget != null) {
					return newTarget;
				}
			}
			current = current.getSuperclass();
		}
		return null;
	}
}