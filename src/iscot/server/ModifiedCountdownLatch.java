package iscot.server;

public class ModifiedCountdownLatch {

    private int count;
    public ModifiedCountdownLatch(int count){
        this.count = count;
    }

    public synchronized void countdown (){
        if(count > 0){
            count--;
            if(count == 0){
                notifyAll();
            }
        }
    }

    public synchronized void await(int waitPeriod) throws InterruptedException {
        long tempoLimite = System.currentTimeMillis() + waitPeriod;
        
        long tempoRestante = waitPeriod;

        while (count > 0 && tempoRestante > 0) {
            wait(tempoRestante);
            tempoRestante = tempoLimite - System.currentTimeMillis();
        }
    }
}
