package org.poo.data;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.alg.shortestpath.DijkstraShortestPath;

import java.util.Map;

/**
 * Clasa care gestioneaza un graf ponderat pentru conversia valutara,
 * folosind algoritmul lui Dijkstra pentru a gasi cele mai eficiente conversii.
 */
public class ExchangeRateGraph {
    private final Graph<String, DefaultWeightedEdge> graph;

    /**
     * Constructor care creeaza un graf al cursurilor de schimb pe baza unei harti de rate valutare.
     *
     * @param exchangeRates Harta care contine cursurile de schimb intre valute.
     */
    public ExchangeRateGraph(final Map<String, Map<String, Double>> exchangeRates) {
        this.graph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);
        buildGraph(exchangeRates);
    }

    /**
     * Construieste graful pe baza unei harti de cursuri de schimb.
     * Adauga varfuri si muchii in graf pentru fiecare valuta si rata de schimb.
     *
     * @param exchangeRates Harta care contine ratele de schimb intre valute.
     */
    private void buildGraph(final Map<String, Map<String, Double>> exchangeRates) {
        // Adauga varfuri pentru fiecare valuta
        exchangeRates.keySet().forEach(graph::addVertex);
        // Adauga muchii directionate si ponderi pentru fiecare pereche de valute
        exchangeRates.forEach((from, rates) ->
                rates.forEach((to, rate) -> {
                    graph.addVertex(to);
                    // Adauga muchie de la valuta "from" la "to" cu greutatea corespunzatoare
                    DefaultWeightedEdge edgeForward = graph.addEdge(from, to);
                    if (edgeForward != null) {
                        graph.setEdgeWeight(edgeForward, rate);
                    }
                    // Adauga muchie inversa de la "to" la "from" cu rata reciproca
                    DefaultWeightedEdge edgeBackward = graph.addEdge(to, from);
                    if (edgeBackward != null) {
                        graph.setEdgeWeight(edgeBackward, 1 / rate);
                    }
                })
        );
    }

    /**
     * Converteste o suma de bani dintr-o valuta in alta.
     * Cauta cel mai scurt drum intre valute in graf si calculeaza rata de conversie cumulativa.
     *
     * @param fromCurrency Valuta initiala.
     * @param toCurrency   Valuta tinta.
     * @param amount       Suma de bani in valuta initiala.
     * @return Suma convertita in valuta tinta.
     * @throws IllegalArgumentException Daca una dintre valute nu exista in graf
     *                                  sau daca nu exista un drum intre ele.
     */
    public double convertAmount(final String fromCurrency,
                                final String toCurrency, final double amount) {
        if (!graph.containsVertex(fromCurrency) || !graph.containsVertex(toCurrency)) {
            throw new IllegalArgumentException("Curs de schimb indisponibil.");
        }
        // Cauta cel mai scurt drum intre valutele specificate
        var path = DijkstraShortestPath.findPathBetween(graph, fromCurrency, toCurrency);
        if (path == null) {
            throw new IllegalArgumentException("Nu exista un drum intre valutele specificate.");
        }
        // Calculeaza rata de conversie cumulativa pe baza drumului gasit
        double conversionRate = 1;
        for (DefaultWeightedEdge edge : path.getEdgeList()) {
            conversionRate *= graph.getEdgeWeight(edge);
        }
        return amount * conversionRate;
    }
}
