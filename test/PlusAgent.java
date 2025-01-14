package test;

import test.TopicManagerSingleton.TopicManager;

public class PlusAgent implements Agent {

    public Topic subs;
    public Topic subs1;
    public Topic pubs;

    public Double x , y;
    public PlusAgent(String[]subs , String[] pubs){
        this.subs = TopicManagerSingleton.get().getTopic(subs[0]);
        this.subs1 = TopicManagerSingleton.get().getTopic(subs[1]);
        this.subs.subscribe(this);
        this.subs1.subscribe(this);
        this.pubs = TopicManagerSingleton.get().getTopic(pubs[0]);
        //this.pubs.addPublisher(this);

        x = 0.0;
        y = 0.0;
    }
    @Override
    public String getName() {
        return "PlusAgent";
    }

    @Override
    public void reset() {
        subs = null;
        subs1 = null;
        pubs = null;
        x = 0.0;
        y = 0.0;
    }

    @Override
    public void callback(String topic, Message msg) {
        if(topic.equals(subs.name)){
            x = msg.asDouble;
        }
        if(topic.equals(subs1.name)){
            y = msg.asDouble;
        }
        if(!Double.isNaN(x)&& !Double.isNaN(y)){
            double result = x + y;
            pubs.publish(new Message(result));
        }

    }

    @Override
    public void close() {
        subs.unsubscribe(this);
        subs1.unsubscribe(this);
        pubs.removePublisher(this);
        reset();
    }
}
