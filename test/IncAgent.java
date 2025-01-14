package test;

public class IncAgent implements Agent {

    public Topic subs;
    public Topic pubs;
    public Double num;
    public IncAgent(String[] subs , String[] pubs){
        this.subs = TopicManagerSingleton.get().getTopic(subs[0]);
        this.subs.subscribe(this);
        this.pubs = TopicManagerSingleton.get().getTopic(pubs[0]);
        this.pubs.addPublisher(this);
        num = 0.0;
    }

    @Override
    public String getName() {
        return "IncAgent";
    }

    @Override
    public void reset() {
        num = 0.0;
    }

    @Override
    public void callback(String topic, Message msg) {
        if(topic.equals(subs.name)){
            num = msg.asDouble + 1;
            pubs.publish(new Message(num));
        }
    }

    @Override
    public void close() {
        subs.unsubscribe(this);
        pubs.removePublisher(this);
        this.reset();
    }
}
