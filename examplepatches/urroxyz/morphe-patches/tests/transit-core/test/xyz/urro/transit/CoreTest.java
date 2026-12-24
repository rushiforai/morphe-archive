package xyz.urro.transit;
public class CoreTest {
 static void eq(Object a,Object b) { if(!a.equals(b))throw new AssertionError(a+" != "+b); }
 public static void main(String[] args) {
  eq(ReminderFormatter.STOPS,"Get bike in {N} stop[s]");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,2,"Retrieve bike in {N} stop[s].","old"),"Get bike in 2 stops");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.NEXT,-1,"Retrieve bike SOON. You're next!","old"),"Get bike SOON. You're next");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.CURRENT,-1,"Retrieve bike NOW. It's your stop!","old"),"Get bike NOW. It's your stop");
  eq(ReminderFormatter.NEXT,"Get bike SOON. You're next");
  eq(ReminderFormatter.CURRENT,"Get bike NOW. It's your stop");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,2,"My custom reminder!","old"),"My custom reminder!");
  for(int n:new int[]{0,1,2,4})eq(ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,n,null,"old"),"Get bike in "+n+" stop"+(n==1?"":"s"));
  eq(ReminderFormatter.render(false,ReminderFormatter.Event.STOPS,2,null,"old"),"old");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,2,"{N} [away] 🚲 {BAD}","old"),"2 away 🚲 {BAD}");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,1,"{N} [away]","old"),"1 ");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,2,"[bad","old"),"[bad");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.NEXT,2,"{N} [x]","old"),"{N} [x]");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.NEXT,-1,null,"old"),ReminderFormatter.NEXT);
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.CURRENT,-1,null,"old"),ReminderFormatter.CURRENT);
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,2,"x".repeat(501),"old"),"Get bike in 2 stops");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.OTHER,2,null,"old"),"old");
  eq(ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,-1,null,"old"),"old");
  System.out.println("PASS: reminder formatter checks");
 }
}
