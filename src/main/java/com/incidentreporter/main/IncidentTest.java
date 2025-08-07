package com.incidentreporter.main;

import com.incidentreporter.loader.IncidentCorpusLoader;
import com.incidentreporter.model.Incident;

import java.util.List;

public class IncidentTest {
    public static void main(String[] args) {
        List<Incident> corpus = IncidentCorpusLoader.loadCorpus();
        System.out.println("✅ Loaded incidents: " + corpus.size());
        System.out.println(corpus.get(0));  // Print first one
    }
}
