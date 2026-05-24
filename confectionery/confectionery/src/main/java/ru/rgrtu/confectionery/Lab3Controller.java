package ru.rgrtu.confectionery;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import ru.rgrtu.confectionery.data.Product;
import ru.rgrtu.confectionery.data.ProductShort;
import ru.rgrtu.confectionery.data.RestIncome;
import ru.rgrtu.confectionery.data.RestPercent;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller("lab3")
public class Lab3Controller {

    @GetMapping("/lab3")
    public ModelAndView products() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("lab3/statement");
        modelAndView.addObject("products", getProducts());
        return modelAndView;
    }

    @PostMapping("/lab3/getProduct")
    public String product(
            @RequestParam Long productId,
            Model model) {
        model.addAttribute("product", getProduct(productId));
        return "lab3/statement";
    }

    @PostMapping("/lab3/updateProduct")
    public String updateProduct(
            @RequestParam Long productId,
            @RequestParam String description,
            Model model
    ) {
        updateProductDescription(productId, description);
        //model.addAttribute("product", getProduct(productId));
        return "lab3/statement";
    }

    @PostMapping("/lab3/getIncome")
    public String findIncome(@RequestParam String startDate,
                             @RequestParam String endDate,
                             Model model) {
        model.addAttribute("restIncome", getRestIncome(startDate, endDate));
        return "lab3/statement";
    }

    @PostMapping("/lab3/getIncomePercent")
    public String getIncomePercent(
            @RequestParam Long restaurantId,
            @RequestParam String startDate1,
            @RequestParam String endDate1,
            Model model
    ) {
        model.addAttribute(
                "incomePercent",
                getRestaurantIncomePercent(restaurantId, startDate1, endDate1)
        );
        return "lab3/statement";
    }

private List<Product> getProducts() {
    List<Product> products = new ArrayList<>();
    try (
            Connection connection = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/confectionery",
                    "postgres",
                    "1111"
            )
    ) {
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(
                "SELECT * FROM get_all_products();"
        );
        while (resultSet.next()) {
            Long productId =
                    resultSet.getLong("КодИзделия");
            Long categoryId =
                    resultSet.getLong("НомерКатегории");
            String name =
                    resultSet.getString("Название");
            String description =
                    resultSet.getString("Описание");
            Integer nutritionValue =
                    resultSet.getInt("ПищеваяЦенность");
            Double currentPrice =
                    resultSet.getDouble("ТекущаяСтоимость");
            products.add(
                    new Product(
                            productId,
                            categoryId,
                            name,
                            description,
                            nutritionValue,
                            currentPrice
                    )
            );
        }
    } catch (Exception e) {
        e.printStackTrace();
        return Collections.emptyList();
    }
    return products;
}

    private ProductShort getProduct(Long productId) {
        try (
                Connection connection = DriverManager.getConnection(
                        "jdbc:postgresql://localhost:5432/confectionery",
                        "postgres",
                        "1111"
                )
        ) {
            PreparedStatement statement =
                    connection.prepareStatement(
                            "SELECT * " +
                                    "FROM get_product_by_id(?) " +
                                    "AS (" +
                                    "КодИзделия INT, " +
                                    "Название VARCHAR, " +
                                    "Описание VARCHAR, " +
                                    "ТекущаяСтоимость FLOAT" +
                                    ");"
                    );
            statement.setLong(1, productId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                Long id =
                        resultSet.getLong("КодИзделия");
                String name =
                        resultSet.getString("Название");
                String description =
                        resultSet.getString("Описание");
                return new ProductShort(
                        id,
                        name,
                        description
                );
            }
        } catch (Exception e) {

            e.printStackTrace();
        }
        return null;
    }

    private void updateProductDescription(Long productId, String description) {
        try (
                Connection connection = DriverManager.getConnection(
                        "jdbc:postgresql://localhost:5432/confectionery",
                        "postgres",
                        "1111"
                )
        ) {
            CallableStatement statement =
                    connection.prepareCall(
                            "CALL update_product_description(?, ?)"
                    );
            statement.setLong(1, productId);
            statement.setString(2, description);
            statement.execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<RestIncome> getRestIncome(String startDate, String endDate) {
        List<RestIncome> result = new ArrayList<>();
        String sql =
                "SELECT * FROM get_restaurants_income(?::timestamp, ?::timestamp);";
        try (
                Connection connection = DriverManager.getConnection(
                        "jdbc:postgresql://localhost:5432/confectionery",
                        "postgres",
                        "1111"
                )
        ) {
            PreparedStatement statement =
                    connection.prepareStatement(sql);
            statement.setString(1, startDate);
            statement.setString(2, endDate);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                Long restaurantId =
                        rs.getLong("restaurant_id");
                String address =
                        rs.getString("address");
                Double income =
                        rs.getDouble("income");
                result.add(
                        new RestIncome(
                                address,
                                income
                        )
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
        return result;
    }

    private RestPercent getRestaurantIncomePercent(
            Long restaurantId,
            String startDate,
            String endDate
    ) {
        try (
                Connection connection = DriverManager.getConnection(
                        "jdbc:postgresql://localhost:5432/confectionery",
                        "postgres",
                        "1111"
                )
        ) {
            PreparedStatement statement =
                    connection.prepareStatement(
                            "SELECT get_restaurant_income_percent_by_period(" +
                                    "?::bigint, ?::timestamp, ?::timestamp)"
                    );
            statement.setLong(1, restaurantId);
            statement.setString(2, startDate);
            statement.setString(3, endDate);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {

                int percent = rs.getInt(1);

                return new RestPercent(
                        restaurantId,
                        percent
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
