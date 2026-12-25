import java.util.*;

public class app{
    static final int Limit_rupees = 60;
    static final int costing = 30;
    static final int prompt_len = 500; // These are made up costs !!!
    static final int repeats = 3;
    static final int questions_per_min = 4;

    static final Map<String, Integer> spent = new HashMap<>();
    static final Map<String, String> last_p = new HashMap<>();
    static final Map<String, Integer> repeat_p = new HashMap<>();
    static final Map<String, Deque<Long>> callt = new HashMap<>();
    static final Set<String> paused = new HashSet<>(); // if you don't know what this does it basically creates an empty notebook that puts everything in it so I can
                                                        // call it anytime.

    static String Fake_model(String prompt){
        return "ANSWERED"; //fake replies this is a dummy ai model to check
    }

    static String ask(String agent, String prompt){
        if(paused.contains(agent)) return "PAUSED: in a wait state";
        if(prompt.length() > prompt_len) return "REJECTED: your question is too long";

        int count = prompt.equals(last_p.get(agent)) ? repeat_p.get(agent) + 1 : 1;
        last_p.put(agent,prompt);
        repeat_p.put(agent,count);

        long now = System.currentTimeMillis();
        Deque<Long> times = callt.computeIfAbsent(agent,k -> new ArrayDeque<>());
        while(!times.isEmpty() && now - times.peekFirst() > 60_000){
            times.pollFirst();
        }

        if(count > repeats || times.size() >= questions_per_min){
            paused.add(agent);
            return "PAUSED";
        }

        int used = spent.getOrDefault(agent, 0);
        if (used + costing > Limit_rupees) return "STOPPED: this agent has used its money";
        String reply = Fake_model(prompt);
        spent.put(agent,used + costing);
        times.addLast(now);
        return  reply;
    }
        static void unpause(String agent){
            paused.remove(agent);
            last_p.remove(agent);
            repeat_p.remove(agent);
            callt.remove(agent);
        }

        static void show(String agent, String prompt){
            System.out.println(agent + " " + ask(agent,prompt));
        }

        public static void main(String[] args){
            System.out.println("repeat loop");
            for(int i = 0; i < 4; i++) show("agent a", "hello");

            System.out.println("healthy agent");
            show("agent b","What are the library timing");

            System.out.println("Too many calls");
            for(int i = 0; i < 6; i++) show("agent c","questions" + i);

            System.out.println("unpause , then budget runs out");
            unpause("agent c");
            show("agent c", "one more");
            show("agent c", "and another");

            System.out.println("Long promts");
            show("agent b" , "x".repeat(501));



        


    }

    
}
