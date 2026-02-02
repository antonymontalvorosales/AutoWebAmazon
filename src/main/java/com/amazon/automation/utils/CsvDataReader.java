package com.amazon.automation.utils;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class CsvDataReader {

    // Ajustar el path al archivo real
    private static final String CSV_PATH = "src/test/resources/data/Data_Amazon.csv";

    /**
     * Devuelve una lista de mapas con la data de los casos seleccionados.
     * @param numCaso puede ser "ALL" o una lista separada por comas (ej. "3,10,20")
     */
    public static List<Map<String, String>> getTestData(String numCaso) {
        List<Map<String, String>> dataList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(CSV_PATH))) {
            String[] header = reader.readNext(); // primera fila con nombres de columnas
            String[] line;

            // Parsear numCaso
            Set<String> casosSeleccionados = new HashSet<>();
            boolean ejecutarTodos = numCaso.equalsIgnoreCase("ALL");

            if (!ejecutarTodos) {
                String[] casos = numCaso.split(",");
                for (String c : casos) {
                    casosSeleccionados.add(c.trim());
                }
            }

            while ((line = reader.readNext()) != null) {
                String casoActual = line[0]; // columna num_caso
                if (ejecutarTodos || casosSeleccionados.contains(casoActual)) {
                    Map<String, String> data = new HashMap<>();
                    for (int i = 0; i < header.length; i++) {
                        // Evitar NullPointer si alguna celda está vacía
                        data.put(header[i], line.length > i ? line[i] : "");
                    }
                    dataList.add(data);
                }
            }
        } catch (IOException | CsvValidationException e) {
            e.printStackTrace();
        }

        return dataList;
    }
}
