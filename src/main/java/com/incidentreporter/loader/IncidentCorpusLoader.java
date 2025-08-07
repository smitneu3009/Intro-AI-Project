package com.incidentreporter.loader;

import com.incidentreporter.model.Incident;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class IncidentCorpusLoader {

    public static List<Incident> loadCorpus() {
        List<Incident> incidents = new ArrayList<>();

        try {
            InputStream input = IncidentCorpusLoader.class
                .getClassLoader()
                .getResourceAsStream("data/incident_corpus_5000.csv");

            if (input == null) {
                throw new RuntimeException("Could not find incident_corpus_5000.csv");
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(input));
            String line;

            // Skip header
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length == 4) {
                    Incident inc = new Incident(parts[0], parts[1], parts[2], parts[3]);
                    incidents.add(inc);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return incidents;
    }
}
