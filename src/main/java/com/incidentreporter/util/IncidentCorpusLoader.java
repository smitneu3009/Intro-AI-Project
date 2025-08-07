package com.incidentreporter.util;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

@Component
public class IncidentCorpusLoader {

    public static class IncidentExample {
        public String incident, category, severity, resolution;

        public IncidentExample(String i, String c, String s, String r) {
            this.incident = i;
            this.category = c;
            this.severity = s;
            this.resolution = r;
        }

        @Override
        public String toString() {
            return String.format("""
                Incident: %s
                Category: %s
                Severity: %s
                Resolution: %s
                """, incident, category, severity, resolution);
        }
    }

    private final List<IncidentExample> examples = new ArrayList<>();

    public List<IncidentExample> getExamples() {
        return examples;
    }

    @PostConstruct
    public void loadCorpus() throws Exception {
        try (CSVReader reader = new CSVReader(new FileReader("src/main/resources/data/incident_corpus_5000.csv"))) {
            String[] line;
            reader.readNext(); // skip header
            while ((line = reader.readNext()) != null) {
                if (line.length >= 4) {
                    examples.add(new IncidentExample(line[0], line[1], line[2], line[3]));
                }
            }
            System.out.println("✅ Corpus loaded: " + examples.size() + " examples.");
        }
    }
}
