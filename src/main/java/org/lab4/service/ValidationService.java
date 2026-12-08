package org.lab4.service;

import org.lab4.entity.Point;
import org.lab4.exceptions.ValidationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ValidationService {

    private static final String OK_MESSAGE = "Верное значение.";
    private static final Pattern INT = Pattern.compile("-?\\d{1,9}");
    private static final Pattern DECIMAL = Pattern.compile("-?\\d+([.,]\\d+)?");

    public static List<Point> validateParams(String x_str, String y_str, List<String> rs_str) throws ValidationException {
        String xMsg = OK_MESSAGE;
        String yMsg = OK_MESSAGE;
        String rMsg = OK_MESSAGE;
        List<Point> pointList = new ArrayList<>();
        List<Integer> validatedRs = new ArrayList<>();
        List<String> rErrors = new ArrayList<>();
        Double x = null;
        Double y = null;

        try {
            x = validateX(x_str);
        } catch (ValidationException e) {
            xMsg = e.getMessage();
        }

        try {
            y = validateY(y_str);
        } catch (ValidationException e) {
            yMsg = e.getMessage();
        }

        if (rs_str == null || rs_str.isEmpty()) {
            rMsg = "Выберите хотя бы одно значение R.";
        } else if (rs_str.size() > 5) {
            rMsg = "Слишком много значений R.";
        } else {
            for (String r : rs_str) {
                try {
                    validatedRs.add(validateR(r));
                } catch (ValidationException e) {
                    rErrors.add(e.getMessage());
                }
            }
            if (!rErrors.isEmpty()) {
                rMsg = String.join(" ", rErrors);
            }
        }

        if (!xMsg.equals(OK_MESSAGE) || !yMsg.equals(OK_MESSAGE) || !rMsg.equals(OK_MESSAGE)) {
            throw new ValidationException(List.of(xMsg, yMsg, rMsg));
        }
        for (Integer r : validatedRs) {
            pointList.add(new Point(x, y, r));
        }
        return pointList;
    }

    public static double validateX(String s) {
        if (s == null || s.trim().isEmpty()) {
            throw new ValidationException("Не введён X.");
        }
        if (!DECIMAL.matcher(s.trim()).matches()) {
            throw new ValidationException("X должен быть числом");
        }
        double x = Double.parseDouble(s.trim().replace(',', '.'));
        if (x < -2 || x > 2) {
            throw new ValidationException("X должен быть от -2 до 2");
        }
        if (x * 2 != Math.rint(x * 2)) {
            throw new ValidationException("X должен быть кратен 0.5");
        }
        return x;
    }

    public static double validateY(String s) {
        if (s == null || s.trim().isEmpty()) {
            throw new ValidationException("Не введён Y.");
        }
        if (!DECIMAL.matcher(s.trim()).matches()) {
            throw new ValidationException("Y должен быть числом");
        }
        double y = Double.parseDouble(s.trim().replace(',', '.'));
        if (y <= -5 || y >= 5) {
            throw new ValidationException("Y должен быть в интервале (-5, 5)");
        }
        return y;
    }

    public static int validateR(String s) {
        if (s == null || s.trim().isEmpty()) {
            throw new ValidationException("Не введён R.");
        }
        if (!INT.matcher(s.trim()).matches()) {
            throw new ValidationException("R должен быть целым числом");
        }
        int r = Integer.parseInt(s.trim());
        if (r < 1 || r > 5) {
            throw new ValidationException("R должен быть от 1 до 5");
        }
        return r;
    }

    public static boolean checkIfInsideFigure(double x, double y, double r) {
        if (x >= 0 && y <= 0) return x <= r && y >= -r;
        if (x <= 0 && y <= 0) return x * x + y * y <= r * r / 4;
        if (x <= 0 && y >= 0) return y <= x / 2 + y / 2;
        return false;
    }

    public String getFormattedTimestamp(Instant time) {
        if (time == null) {
            return "Очистка ещё не выполнялась";
        }
        return DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.of("Europe/Moscow")).format(time);
    }
}