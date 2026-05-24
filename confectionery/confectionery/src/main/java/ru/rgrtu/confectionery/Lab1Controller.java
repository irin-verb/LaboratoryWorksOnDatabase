package ru.rgrtu.confectionery;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class Lab1Controller {

    @GetMapping("/lab1")
    public ModelAndView index() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("lab1/connection");
        modelAndView.addObject("info", getConnectionInfoByDataSource());
        return modelAndView;
    }


    private Map<String, String> getConnectionInfoByDriverManager() {

        String url = "jdbc:postgresql://localhost:5432/confectionery";
        String user = "postgres";
        String password = "1111";

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            Map<String, String> properties = new LinkedHashMap<>();

            DatabaseMetaData metaData = connection.getMetaData();
            properties.put("URL", metaData.getURL());
            properties.put("Driver name", metaData.getDriverName());
            properties.put("Driver version", metaData.getDriverVersion());

            return properties;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private Map<String, String> getConnectionInfoByDataSource() {

        org.postgresql.ds.PGSimpleDataSource dataSource = new org.postgresql.ds.PGSimpleDataSource();

        dataSource.setServerNames(new String[]{"localhost"});
        dataSource.setDatabaseName("confectionery");
        dataSource.setPortNumbers(new int[]{5432});
        dataSource.setUser("postgres");
        dataSource.setPassword("1111");

        try (Connection connection = dataSource.getConnection()) {
            Map<String, String> properties = new LinkedHashMap<>();

            DatabaseMetaData metaData = connection.getMetaData();
            properties.put("URL", metaData.getURL());
            properties.put("Driver name", metaData.getDriverName());
            properties.put("Driver version", metaData.getDriverVersion());

            return properties;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    @Autowired
    private DataSource springDataSource;

    private Map<String, String> getConnectionInfoBySpringDataSource() {
        try (Connection connection = springDataSource.getConnection()) {
            Map<String, String> properties = new LinkedHashMap<>();

            DatabaseMetaData metaData = connection.getMetaData();
            properties.put("URL", metaData.getURL());
            properties.put("Driver name", metaData.getDriverName());
            properties.put("Driver version", metaData.getDriverVersion());

            return properties;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }




}
