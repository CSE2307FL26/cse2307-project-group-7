# CSE2307 - Group 7 Bank Application


CSE2307 - Group 7 Bank Application
Iteration 2

Completed User Stories:

Iteration 1:
- Deposit money into an existing account.
- Withdraw money from an account.
- Check account balances.
- View transaction history.
- Create additional bank accounts.
- Close existing accounts.
- Transfer money between accounts.
- Collect account fees.
- Add interest payments.

Iteration 2:
- Create a user account.
- Log in to the application.
- View all accounts and balances.
- Receive transaction receipts.
- Filter transaction history by transaction type.
- Filter transaction history by date range.
- Save and load customer and account data.
- Log out without closing the application.

Iteration 3: 
- Customer can merge 2 existing accounts. 
- Two customers can open a joint account.
- View total balance across all accounts 
- Update username and password.
- Customer can freeze their accounts.
- Customer can unfreeze their accounts.
- Filter transactions by amount 
- Add nicknames to accounts 

How to Compile and Run:

From the repository root, run:

./runApp.sh

Alternatively:

mkdir -p out
javac -d out src/main/*.java
java -cp out main.MainMenu

How to Run Unit Tests:

./runTests.sh

Java 17 or newer is required for the test suite.
