package agent.flow;

public class FlowController {
    private final long capacity;
    private final long rate;
    private long tokens;
    private long lastRefillTime;
    
    public FlowController(long rate, long capacity) {
        this.rate = rate;
        this.capacity = capacity;
        this.tokens = capacity;
        this.lastRefillTime = System.currentTimeMillis();
    }
    
    public FlowController(long rate) {
        this(rate, rate * 2);
    }
    
    public synchronized boolean tryAcquire() {
        refill();
        if (tokens > 0) {
            tokens--;
            return true;
        }
        return false;
    }
    
    private void refill() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastRefillTime;
        if (elapsed > 0) {
            long newTokens = elapsed * rate / 1000;
            if (newTokens > 0) {
                tokens = Math.min(tokens + newTokens, capacity);
                lastRefillTime = now;
            }
        }
    }
}