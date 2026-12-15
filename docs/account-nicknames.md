# Account nicknames

As a customer, I want to name my accounts so I can tell which one is for rent,
savings, or everyday spending.

Choose option 21, enter one of your account IDs, and type a nickname. Names can
contain spaces. Blank names are rejected, and extra spaces at the start and end
are removed. The name shows up beside the account ID when you select an account
or view all accounts. It is saved with the rest of the account data when you log
out or exit normally.

An account still uses its ID, so two accounts can have the same nickname.
Older saved accounts start without a nickname. Renaming does not change the
balance or transaction history.

Run `./runTests.sh` to check the tests. The added tests cover renaming, blank
names, account selection, displaying names, and saving and loading a nickname.
To try it yourself, run `./runApp.sh`, create an account, rename it, then log out
and back in. Check option 13 to see the saved name.

This branch starts from `development` and only adds nicknames. Option 21 leaves
room for the unfreeze and joint-account options in the other feature branches.
