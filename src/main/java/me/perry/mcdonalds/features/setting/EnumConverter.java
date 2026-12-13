package me.perry.mcdonalds.features.setting;

import com.google.common.base.Converter;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class EnumConverter extends Converter<Enum, JsonElement> {
   private final Class<? extends Enum> clazz;

   public EnumConverter(Class<? extends Enum> clazz) {
      this.clazz = clazz;
   }

   public static int currentEnum(Enum clazz) {
      return clazz.ordinal();
   }

   public static Enum<?> increaseEnum(Enum<?> clazz) {
      Enum<?>[] constants = clazz.getDeclaringClass().getEnumConstants();
      return constants[(clazz.ordinal() + 1) % constants.length];
   }

   public static String getProperName(Enum clazz) {
      return Character.toUpperCase(clazz.name().charAt(0)) + clazz.name().toLowerCase().substring(1);
   }

   public JsonElement doForward(Enum anEnum) {
      return new JsonPrimitive(anEnum.toString());
   }

   public Enum doBackward(JsonElement jsonElement) {
      try {
         return Enum.valueOf(this.clazz, jsonElement.getAsString());
      } catch (IllegalArgumentException var3) {
         return null;
      }
   }
}
