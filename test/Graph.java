package test;

import java.util.*;

import test.TopicManagerSingleton.TopicManager;

public class Graph extends ArrayList<Node>{

    public boolean hasCycles() {
        for(Node n : this) {
            if(n.hasCycles()) {
                return true;
            }
        }
        return false;
    }
    private HashMap<String, Node> NodesHelper;
    private Node getNode(String name)
    {
        if(!NodesHelper.containsKey(name))
        {
            NodesHelper.put(name, new Node(name));

        }
        return NodesHelper.get(name);
    }
    public void createFromTopics()
    {
        clear();
        NodesHelper = new HashMap<>();
        TopicManager tm = TopicManagerSingleton.get();
        for(Topic t : tm.getTopics())
        {
            Node tn = getNode("T" + t.name);
            for(Agent a : t.getSubs())
            {
                Node as = getNode("A" + a.getName());
                tn.addEdge(as);
            }
            for(Agent a : t.getPubs())
            {
                Node ap = getNode("A" + a.getName());
                ap.addEdge(tn);
            }
        }
        addAll(NodesHelper.values());
    }
}
