package com.mabel.app.adapter.out.csv;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class CsvReader {


    // Generic parsing for CSV where the caller supplies the building method, here mapper
    // T, enforces that the return type of the mapper matches the parse return tpe
    //      The supplier must build the same type as the outer function
    public <T> List<T> parse(InputStream input, Function<String[], T> mapper) throws IOException {

        try(BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {
            List<T> results = new ArrayList<>();
            String line;
            while((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                results.add(mapper.apply(fields));
            }
            return results;
        }
    }


}
