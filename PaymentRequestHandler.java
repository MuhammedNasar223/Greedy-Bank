import java.time.LocalDateTime;
import java.time.Duration;

public class PaymentRequestHandler{
  double[] balance;
  int [] accountsThatAreOver;
  int accountsOverCount;
  Request head;
  int size;
  int processRate;
  double overdraftFee;
  LocalDateTime lastTime;

public static class Request{
  /* this class represents a payment request where each equest handles an amount
  and the next request using a linked list.*/

  int account;
  double amount;
  Request next;

Request(int account, double amount){
  this.account = account;
  this.amount = amount;
  this.next = null;

}

}
/* This constructor sets up a new handler that processes requests with a 
   * provided overdraft fee and initializes the value
   */
public PaymentRequestHandler(int processRate, double overdraftFee, int numAccounts){
      this.processRate = processRate;
      this.overdraftFee = overdraftFee;
      this.balance = new double[numAccounts];
      this.accountsThatAreOver = new int[numAccounts];
      this.accountsOverCount = 0;
      this.head = null;
      this.size = 0;
      this.lastTime = BankTime.now();


}
/* This method adds money to the provided account
   * If the account that was previously ovderdrawn is now not, it gets removed from the overdrawn list.
   */
public double deposit(int account, double amount){
  
  double newBalance = balance[account] + amount;
  balance[account] = newBalance;
  if(newBalance >= 0){
  clearOverdrawn(account);

  }
  return newBalance;
}
// returns the balance of a certain account that is passed in.
public double getBalance(int account){
  return balance[account];
}
/*This method adds a new payment request to the linked list
 * Larger payment requests are placed first in list.
 * if the account is overdrawn, it won't be accepted.
 */
public boolean submitRequest(int account, double amount){
  processLast();
    if(isAccOver(account)){
    return false;
    }
    Request newRequest = new Request(account, amount);
    if(head == null ){
        head = newRequest;
      }
    else if(amount > head.amount) {
      newRequest.next = head;
      head = newRequest;
    }
    else{
    Request current = head;
    while(current.next != null && current.next.amount > amount){
    current = current.next;

    }
    newRequest.next = current.next;
    current.next = newRequest;

    }
    size++;
    lastTime = BankTime.now();
    return true;

}
/*This method processes all requests in the queue
 * it also calculates how long it will take in seconds
 */
public Duration processRemaining(){
    int numOfRequests = size;
    processAll();
    double timeSec = (double) numOfRequests / processRate;
    long totalSecRounded = (long) Math.ceil(timeSec);
    return Duration.ofSeconds(totalSecRounded);


}
// Over here, we process every request one by one until the list is empty
public void processAll(){
  while(head != null){
  processOne();
  }
  }
  // This method checks one by one whether an account is in the overdrawn list.
public boolean isAccOver(int account){
  for(int i = 0; i < accountsOverCount; i++){
    if(accountsThatAreOver[i] == account){
    return true; 
}


}
return false;


}
//If an account is not in the overdrawn list and it should be, this method puts that account there.
public void markOverdrawnAcc(int account){
  boolean alreadyOverdrawn = isAccOver(account);

  if(!alreadyOverdrawn){
    accountsThatAreOver[accountsOverCount] = account;
    accountsOverCount = accountsOverCount + 1;

}

}
//this method removes an account from the overdrawn list after the balance becomes positive.
public void clearOverdrawn(int account){
    for(int i=0; i < accountsOverCount; i++){
      if(accountsThatAreOver[i] == account){
        for(int j=i; j<accountsOverCount-1; j++){
          accountsThatAreOver[j] =accountsThatAreOver[j+1];
        }
        accountsOverCount--;
        return;
      }
 
    }
  }
   /*One payment request is processed from the front of the queue
   * the balance gets updated and the request is removed
   * an overdraft fee is applied if the balance goes below zero
   */
public void processOne(){
    if(head==null){
      return;
    }
    Request first = head;
    head = head.next;
    size = size-1;
    int accountNum = first.account;
    double amount = first.amount;
    balance[accountNum] = balance[accountNum] -amount;
    if(balance[accountNum]<0){
    balance[accountNum] -= overdraftFee;
    markOverdrawnAcc(accountNum);
    }
  }
 /*this method processes as many pedning requests that shouldn've been completed 
  * since the last processed time.
  */
public void processLast(){

    LocalDateTime  currentTime = BankTime.now();
    Duration timePassed =Duration.between(lastTime, currentTime);
    long secondsPassed = timePassed.getSeconds();
    int numRequestsProcessed = (int) (secondsPassed*processRate);

    for(int i=0; i<numRequestsProcessed && head != null; i++){
      processOne();
    }
    if (numRequestsProcessed > 0) {
    lastTime = currentTime;
  }
  }

  








} 