package ru.rgrtu.confectionery;

import ch.qos.logback.core.joran.sanity.Pair;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import ru.rgrtu.confectionery.data.MenuItem;
import ru.rgrtu.confectionery.data.MostActiveCashier;
import ru.rgrtu.confectionery.data.RestIncome;
import ru.rgrtu.confectionery.data.RestMenu;

import java.sql.*;
import java.util.*;

@Controller("lab2")
public class Lab2Controller {
    @GetMapping("/lab2")
    public ModelAndView clients() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("lab2/statement");
        modelAndView.addObject("cashiers", getMostActiveCashiers());
        return modelAndView;
    }

    @PostMapping("/lab2/getMenu")
    public String findClient(@RequestParam Long id, Model model) {
        RestMenu menu = getRestMenu(id);
        model.addAttribute("address", menu.getAddress());
        model.addAttribute("menu", menu.getMenu());
        return "lab2/statement";
    }

    @PostMapping("/lab2/getIncome")
    public String findIncome(@RequestParam(required = false) Long restId,
                             @RequestParam(required = false) String startDate,
                             @RequestParam(required = false) String endDate,
                             Model model) {
        model.addAttribute("restIncome", getRestIncome(restId, startDate, endDate));
        return "lab2/statement";
    }


    private List<MostActiveCashier> getMostActiveCashiers() {
        List<MostActiveCashier> clients = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/confectionery", "postgres", "1111")) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT\n" +
                    "    k.Фамилия,\n" +
                    "    k.Имя,\n" +
                    "    k.НомерТелефона,\n" +
                    "    COUNT(z.НомерЗаказа) AS КоличествоЗаказов\n" +
                    "FROM Кассир k\n" +
                    "JOIN Заказ z\n" +
                    "    ON z.КодКассира = k.КодКассира\n" +
                    "GROUP BY\n" +
                    "    k.КодКассира,\n" +
                    "    k.Фамилия,\n" +
                    "    k.Имя,\n" +
                    "    k.НомерТелефона\n" +
                    "ORDER BY КоличествоЗаказов DESC\n" +
                    "LIMIT 5;\n");
            while (resultSet.next()) {

                String subName = resultSet.getString("Фамилия");
                String name = resultSet.getString("Имя");
                String phoneNumber = resultSet.getString("НомерТелефона");
                Long orderCount = resultSet.getLong("КоличествоЗаказов");
                clients.add(new MostActiveCashier(name, subName, phoneNumber, orderCount));
            }
        } catch (Exception e) {
            return Collections.emptyList();
        }
        return clients;
    }

    private RestMenu getRestMenu(Long restaurantId) {
        List<MenuItem> menu = new ArrayList<>();
        String addr = "";
        try (Connection connection = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/confectionery",
                "postgres",
                "1111")) {

            PreparedStatement statement = connection.prepareStatement(
                    "SELECT\n" +
                            "    r.НомерРесторана,\n" +
                            "    r.Адрес,\n" +
                            "    i.Название,\n" +
                            "    i.Описание,\n" +
                            "    i.ТекущаяСтоимость\n" +
                            "FROM МенюРесторана mr\n" +
                            "JOIN Ресторан r\n" +
                            "    ON r.НомерРесторана = mr.НомерРесторана\n" +
                            "JOIN Изделие i\n" +
                            "    ON i.КодИзделия = mr.КодИзделия\n" +
                            "WHERE r.НомерРесторана = ?;\n");
            statement.setLong(1, restaurantId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                addr = resultSet.getString("Адрес");
                String name = resultSet.getString("Название");
                String descr = resultSet.getString("Описание");
                double price = resultSet.getDouble("ТекущаяСтоимость");
                menu.add(new MenuItem(name, descr, price));
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new RestMenu("", new ArrayList<>());
        }
        return new RestMenu(addr, menu);
    }

    private List<RestIncome> getRestIncome(Long restId, String startDate, String endDate) {
        List<RestIncome> result = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("""
        SELECT
                    r.НомерРесторана,
                    r.Адрес,
                    SUM(z.Стоимость) AS Выручка
                    FROM Ресторан r
                    JOIN Заказ z
                    ON z.НомерРесторана = r.НомерРесторана   
    """);
        Boolean isRest = restId != null;
        Boolean isDates = startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty();

        String where = " WHERE ";
        String restStr = " r.НомерРесторана = ";
        String datesStr = " z.ВремяОформления BETWEEN ";
        String and = " AND ";

        if (isRest) {
            sql.append(where);
            sql.append(restStr);
            sql.append(restId.toString());
        }
        if (isDates) {
            if (isRest) {
                sql.append(and);
            } else {
                sql.append(where);
            }
            sql.append(" z.ВремяОформления BETWEEN ");
            sql.append(startDate);
            sql.append(and);
            sql.append(endDate);
        }
        sql.append("""
        GROUP BY
                    r.НомерРесторана,
                    r.Адрес
    """);
        try (Connection connection = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/confectionery",
                "postgres",
                "1111")) {

            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql.toString());
            while (rs.next()) {
                String address = rs.getString("Адрес");
                double income = rs.getDouble("Выручка");
                result.add(new RestIncome(address, income));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }

        return result;
    }
}
