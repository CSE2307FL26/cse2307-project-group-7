# Filter transactions by amount

As a customer, I want to find transactions within a dollar range so I can review
payments without reading the whole transaction history.

Choose option 22, select an account, and enter a minimum and maximum amount.
Both ends of the range are included. For example, 10 to 50 includes transactions
for exactly $10 and $50. Enter the same amount twice to find an exact amount.
The filter uses the recorded amount for every transaction type, so a $20
withdrawal matches 20 just like a $20 deposit does.

Amounts must be finite, non-negative numbers, and the minimum cannot be larger
than the maximum. Invalid input shows a message and returns to the menu.
Matching transactions keep their original order. Filtering does not change the
account balance or saved history.

Run `./runTests.sh` to check the tests. The added tests cover range boundaries,
exact amounts, different transaction types, empty results, invalid ranges, and
menu input. To try it yourself, run `./runApp.sh`, make a few transactions, and
use option 22 to search for them.

This branch starts from `development` and only adds the amount filter. Option
22 leaves room for the other new menu options, including account nicknames.
