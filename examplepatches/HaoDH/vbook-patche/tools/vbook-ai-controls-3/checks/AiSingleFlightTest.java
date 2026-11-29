package haodh;
import java.util.concurrent.*;
public final class AiSingleFlightTest {
 public static void main(String[] args) throws Exception {
  String a=AiSingleFlight.acquire("engine","book","a");
  ExecutorService workers=Executors.newFixedThreadPool(2);
  Future<String> same=workers.submit(()->AiSingleFlight.acquire("engine","book","a"));
  try {same.get(100,TimeUnit.MILLISECONDS);throw new AssertionError("duplicate entered");}catch(TimeoutException expected){}
  String other=workers.submit(()->AiSingleFlight.acquire("engine","other","a")).get(1,TimeUnit.SECONDS);
  if(AiSingleFlight.release("wrong",a))throw new AssertionError("wrong scope");
  workers.submit(()->AiSingleFlight.release("engine",a)).get();
  String b=same.get(1,TimeUnit.SECONDS);
  if(AiSingleFlight.release("engine",a))throw new AssertionError("double release");
  AiSingleFlight.release("engine",b);AiSingleFlight.release("engine",other);
  String held=AiSingleFlight.acquire("engine","book","a");
  CountDownLatch started=new CountDownLatch(1);Thread interrupted=new Thread(()->{started.countDown();try{AiSingleFlight.acquire("engine","book","a");throw new AssertionError();}catch(IllegalStateException e){if(!Thread.currentThread().isInterrupted())throw new AssertionError("interrupt lost");}});
  interrupted.start();started.await();interrupted.interrupt();interrupted.join(1000);if(interrupted.isAlive())throw new AssertionError("waiter stuck");
  AiSingleFlight.release("engine",held);workers.shutdownNow();if(AiSingleFlight.activeKeys()!=0)throw new AssertionError("leaked entries");
  System.out.println("single-flight concurrency passed");
 }
}
