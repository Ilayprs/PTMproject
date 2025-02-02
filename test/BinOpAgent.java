package test;

import test.TopicManagerSingleton.TopicManager;
import java.util.function.BinaryOperator;

public class BinOpAgent implements Agent {

    String n;
    String t1, t2, t3;
    BinaryOperator<Double> b;
    double value1;
    double value2;
    TopicManager tm;

    public BinOpAgent(String name, String firstTopic, String secondTopic, String out, BinaryOperator<Double> b) {
        tm = TopicManagerSingleton.get();
        t1 = firstTopic;
        t2 = secondTopic;
        t3 = out;
        tm.getTopic(t1).subscribe(this);
        tm.getTopic(t2).subscribe(this);
        tm.getTopic(t3).addPublisher(this);
        this.b = b;
        n = name;
    }

    @Override
    public void callback(String topic, Message msg) {
        if (topic.equals(t1)) {
            value1 = msg.asDouble;
        }if (topic.equals(t2)) {
            value2 = msg.asDouble;
        }

        if (!Double.isNaN(value1) && !Double.isNaN(value2)) {
            Double result = b.apply(value1, value2);
            tm.getTopic(t3).publish(new Message(""+result));
        }
    }

    @Override
    public void reset() {
        value1 = 0.0;
        value2 = 0.0;
    }

    @Override
    public String getName() {
        return n;
    }

    @Override
    public void close() {
        tm.getTopic(n).unsubscribe(this);
        tm.getTopic(t2).unsubscribe(this);
        tm.getTopic(t3).removePublisher(this);
    }
}
