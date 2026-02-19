# My Personal Project

## Mined Out!

- a simple minning game, where the user interacts with a grid of hidden gems/bombs. There are differnt varients of gems, and spending these gems allows the user to play on larger maps with higher quality gems. If the user hits a bomb, then the game will end. In order for a score to be recorded to a leaderboard, the user must choose "back out of the mine".

- The application will be used for entertainment purposes. It is a game to be used by anyone. It is of interest to me as I have always been interested in game design, also it will deal with probabilities and math quite a bit, which is relevent to the kind of work I want to do in the future.

- as a user, I want to be able to randomly choose a tile on a grid to mine.
- as a user, I want that tile to be revealed when I select it.
- as a user, I want the revealed gem to to be added to my collection.
- as a user, I want to be able to spend my gems to play on different grids.
- as a user, I want to be be able to step out of a grid and keep the gems mined.
- as a user, I want my score to be recorded when I leave the mine.
- as a user, I want to have my game end when I hit a bomb, and no score saved. 
- as a user, I want to keep track of an arbitary amount of past grids, which I can access

- As a user, I want to be able to save my current game
- As a user, I want to be able to save the leaderboard
- As a user, I want to be able to load a game/leaderboard

- As a user, I want to have the 'leaderboard' be sorted and display the highest score at the top

- As a user, I want to be able to run the application using a GUI interface
- As a user, I want to be able to choose between a CUI and GUI
- As a user, I want the data saved from one interface to be able to be loaded in either interface


## PHASE 4:


For the overall structure of the project, I think that my model class is designed fairly well. I used an abstract class where applicable, and all of the data is stored in one central point (“TrackedGame”). However, I think there could be large improvements for the UI classes. First off, there is no reason for MainMenu to include both the trackedGame and the User fields, as the trackedGame already includes the User and one of its fields, so this is redundant. The more glaring problem is that some of the UI classes are very long and do many tasks at once. I could improve the design of this project by splitting UI tasks across many more classes instead of having 400+ lines that perform different tasks  in a single class. 
 I think it's important to note that I did refactor my project during phase 2, as I ran into many problems when the data was not stored in a centralized point. Essentially, different classes would cause fields to point to new objects, so there would be duplicates and missing values that just weren’t stored properly. From this experience, I really did learn how useful and important it is to take advantage of abstraction principles. 
So, if I were to improve this project, I ensure that what each class is supposed to do is more clear, and that the class does stick to that one main task. As stated earlier, this is predominantly an issue in my UI classes. 





- As a user. I want key game details to be logged

Phase 4: Task 2 -- EXAMPLE LOG:
Game Log:
Thu Nov 28 17:16:40 PST 2024
Created new user: Evan
Thu Nov 28 17:16:42 PST 2024
1 Gems were found on in basic Mine at position (1,1)
Thu Nov 28 17:16:42 PST 2024
Evan gem count increased by 1
Thu Nov 28 17:16:42 PST 2024
1 Gems were found on in basic Mine at position (2,1)
Thu Nov 28 17:16:42 PST 2024
Evan gem count increased by 1
Thu Nov 28 17:16:45 PST 2024
Evan bought a new Advanced Mine
Thu Nov 28 17:16:51 PST 2024
3 Gems were found on in advanced Mine at position (9,9)
Thu Nov 28 17:16:51 PST 2024
Evan gem count increased by 3
Thu Nov 28 17:16:52 PST 2024
1 Gems were found on in advanced Mine at position (0,9)
Thu Nov 28 17:16:52 PST 2024
Evan gem count increased by 1
Thu Nov 28 17:16:54 PST 2024
1 Gems were found on in advanced Mine at position (1,9)
Thu Nov 28 17:16:54 PST 2024
Evan gem count increased by 1
Thu Nov 28 17:16:55 PST 2024
3 Gems were found on in advanced Mine at position (2,9)
Thu Nov 28 17:16:55 PST 2024
Evan gem count increased by 3
Thu Nov 28 17:16:57 PST 2024
Miner blew up attempting to mine at position (3,9)
Thu Nov 28 17:17:01 PST 2024
Created new user: Joe
Thu Nov 28 17:17:06 PST 2024
1 Gems were found on in basic Mine at position (0,0)
Thu Nov 28 17:17:06 PST 2024
Joe gem count increased by 1
Thu Nov 28 17:17:08 PST 2024
Joe Was added to the leaderboard with 31 Gems
Thu Nov 28 17:17:11 PST 2024
Created new user: Jorry
Thu Nov 28 17:17:13 PST 2024
Game saved# project-k5f2v-2
# project-k5f2v-2
