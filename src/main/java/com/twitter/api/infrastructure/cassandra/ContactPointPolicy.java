package com.twitter.api.infrastructure.cassandra;

import com.datastax.oss.driver.api.core.metadata.Node;
import com.datastax.oss.driver.api.core.session.Session;
import com.datastax.oss.driver.api.core.loadbalancing.NodeDistance;
import com.datastax.oss.driver.api.core.loadbalancing.LoadBalancingPolicy;
import com.datastax.oss.driver.api.core.session.Request;
import com.datastax.oss.driver.api.core.context.DriverContext;
import com.datastax.oss.driver.api.core.config.DefaultDriverOption;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Development only: never route queries to discovered internal pod addresses. */
public class ContactPointPolicy implements LoadBalancingPolicy {
    private final DriverContext context;
    private final Queue<Node> nodes = new ConcurrentLinkedQueue<>();
    public ContactPointPolicy(DriverContext context, String profileName) { this.context = context; }
    @Override public void init(Map<UUID, Node> initial, DistanceReporter reporter) {
        var endpoints = context.getConfig().getDefaultProfile()
                .getStringList(DefaultDriverOption.CONTACT_POINTS).stream().map(value -> {
                    int separator = value.lastIndexOf(':');
                    return new InetSocketAddress(value.substring(0, separator),
                            Integer.parseInt(value.substring(separator + 1)));
                }).toList();
        initial.values().forEach(node -> {
            boolean contact = endpoints.contains(node.getEndPoint().resolve());
            reporter.setDistance(node, contact ? NodeDistance.LOCAL : NodeDistance.IGNORED);
            if (contact) nodes.add(node);
        });
    }
    @Override public Queue<Node> newQueryPlan(Request request, Session session) {
        return new ConcurrentLinkedQueue<>(nodes);
    }
    @Override public void onAdd(Node node) { }
    @Override public void onUp(Node node) {
        // The single forwarded endpoint remains the only eligible node on reconnect.
    }
    @Override public void onDown(Node node) { }
    @Override public void onRemove(Node node) { nodes.remove(node); }
    @Override public void close() { nodes.clear(); }
}
