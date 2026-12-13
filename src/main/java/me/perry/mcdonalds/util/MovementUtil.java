package me.perry.mcdonalds.util;

public class MovementUtil extends RuntimeException {
   public MovementUtil(String msg) {
      super(msg);
      this.setStackTrace(new StackTraceElement[0]);
   }

   @Override
   public synchronized Throwable fillInStackTrace() {
      return this;
   }
}
