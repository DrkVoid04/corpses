package dev.sergiferry.corpses.utils;

public class TimerUtils {
   public static String getCounter(int totalSecs) {
      int hours = totalSecs / 3600;
      int minutes = totalSecs % 3600 / 60;
      int seconds = totalSecs % 60;
      int days = 0;
      if (hours >= 24) {
         days = hours / 24;
         hours %= 24;
      }

      String toreturn = "";
      if (days > 0) {
         toreturn = toreturn + days + "d ";
      }

      if (hours > 0) {
         toreturn = toreturn + hours + "h ";
      }

      if (minutes > 0) {
         toreturn = toreturn + minutes + "m ";
      }

      if (seconds > 0) {
         toreturn = toreturn + seconds + "s ";
      } else if (days <= 0 && hours <= 0 && minutes <= 0) {
         toreturn = toreturn + seconds + "s ";
      }

      if (toreturn.endsWith(" ")) {
         toreturn = toreturn.substring(0, toreturn.length() - 1);
      }

      return toreturn;
   }
}
