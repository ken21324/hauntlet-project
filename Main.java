import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import java.util.Scanner;

public class Main {

    static Scanner input = new Scanner(System.in);
    static Random random = new Random();

    static final int SAFE = 0;
    static final int GHOST = 1;
    static final int VAMPIRE = 2;

    static int floor;
    static int hearts;
    static int candyCorn;
    static boolean ghostShield;
    static final int MAX_HEARTS = 5;

    static String[] itemNames = {"HEART POTION", "GHOST POTION", "BOLTS PHONE", "RAINBOW WAND"};
    static int[] itemCount = new int[4];

    static int[] basePrice = {45, 35, 25, 60};
    static int[] appearChance = {70, 80, 85, 40};
    static int[] maxStock = {2, 2, 3, 1};

    static final String FILE_NAME = "leaderboard.txt";
    static String[] boardNames = new String[500];
    static int[] boardValues = new int[500];
    static int boardSize;

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            clearScreen();
            System.out.println("HAUNTLET - PICK A DOOR");
            System.out.println("START GAME [1]");
            System.out.println("LEADERBOARDS [2]");
            System.out.println("QUIT [3]");
            System.out.println();

            String choice = ask("> ");
            if (choice.equals("1")) {
                playGame();
            } else if (choice.equals("2")) {
                leaderboardMenu();
            } else if (choice.equals("3")) {
                running = false;
            }
        }
        System.out.println("Thanks for playing Hauntlet!");
    }

    static void playGame() {
        floor = 1;
        hearts = 3;
        candyCorn = 0;
        ghostShield = false;
        for (int i = 0; i < 4; i++) {
            itemCount[i] = 0;
        }
        String message = "";

        while (hearts > 0) {
            int[] doors = makeDoors();
            String hint = "";
            String notice = "";
            boolean usedPhone = false;
            boolean doorPicked = false;

            while (!doorPicked) {
                showFloor(message, hint, notice);
                notice = "";
                String choice = ask("Pick a door [1-3], use an item [H/G/B/R], or Q to retire: ").toUpperCase();

                if (choice.equals("1") || choice.equals("2") || choice.equals("3")) {
                    int door = Integer.parseInt(choice) - 1;
                    message = openDoor(doors[door], door + 1);
                    doorPicked = true;

                } else if (choice.equals("H")) {
                    if (itemCount[0] == 0) {
                        notice = "You don't have a Heart Potion!";
                    } else if (hearts >= MAX_HEARTS) {
                        notice = "Your hearts are already full!";
                    } else {
                        itemCount[0]--;
                        hearts++;
                        notice = "Heart Potion used! +1 heart.";
                    }

                } else if (choice.equals("G")) {
                    if (itemCount[1] == 0) {
                        notice = "You don't have a Ghost Potion!";
                    } else if (ghostShield) {
                        notice = "A Ghost Potion is already active!";
                    } else {
                        itemCount[1]--;
                        ghostShield = true;
                        notice = "Ghost Potion used! The next ghost will be blocked.";
                    }

                } else if (choice.equals("B")) {
                    if (itemCount[2] == 0) {
                        notice = "You don't have a Bolts Phone!";
                    } else if (usedPhone) {
                        notice = "Bolt already gave you a hint on this floor!";
                    } else {
                        itemCount[2]--;
                        usedPhone = true;
                        hint = hint + boltsHint(doors) + "\n";
                    }

                } else if (choice.equals("R")) {
                    if (itemCount[3] == 0) {
                        notice = "You don't have a Rainbow Wand!";
                    } else {
                        itemCount[3]--;
                        int safeDoor = randomDoor(doors, true);
                        hint = hint + "RAINBOW WAND: DOOR " + (safeDoor + 1) + " IS SAFE!\n";
                    }

                } else if (choice.equals("Q")) {
                    String sure = ask("Retire and save your score? [Y/N]: ").toUpperCase();
                    if (sure.equals("Y")) {
                        gameOver("YOU RETIRED", message);
                        return;
                    }

                } else {
                    notice = "Invalid choice. Type 1-3, H, G, B, R or Q.";
                }
            }

            if (hearts > 0) {
                floor++;
                if ((floor - 1) % 10 == 0) {
                    stopShop((floor - 1) / 10);
                }
            }
        }

        gameOver("GAME OVER - YOU RAN OUT OF HEARTS", message);
    }

    static void showFloor(String message, String hint, String notice) {
        clearScreen();
        if (!message.equals("")) {
            System.out.println(message);
            System.out.println();
        }
        System.out.println("FLOOR " + floor + " || CANDY CORN: " + candyCorn);
        System.out.print("HEARTS: " + hearts + "/" + MAX_HEARTS);
        if (ghostShield) {
            System.out.print("   [GHOST SHIELD ACTIVE]");
        }
        System.out.println();
        System.out.println("DOOR 1 [1] <--");
        System.out.println("DOOR 2 [2] <--");
        System.out.println("DOOR 3 [3] <--");
        System.out.println();
        if (!hint.equals("")) {
            System.out.println(hint);
        }
        System.out.println("ITEMS:");
        String[] keys = {"H", "G", "B", "R"};
        for (int i = 0; i < 4; i++) {
            if (itemCount[i] > 0) {
                System.out.println("[" + keys[i] + "] " + itemNames[i] + " [STOCK AVAILABLE] x" + itemCount[i]);
            } else {
                System.out.println("[" + keys[i] + "] " + itemNames[i] + " [OUT OF STOCK]");
            }
        }
        System.out.println();
        if (!notice.equals("")) {
            System.out.println(">> " + notice);
            System.out.println();
        }
    }

    static int[] makeDoors() {
        int[] doors = new int[3];

        if (floor < 50) {
            placeInEmptyDoor(doors, GHOST);
            if (floor >= 25 && random.nextInt(100) < 40) {
                placeInEmptyDoor(doors, VAMPIRE);
            }
        } else {
            for (int i = 0; i < 2; i++) {
                if (random.nextInt(100) < 30) {
                    placeInEmptyDoor(doors, VAMPIRE);
                } else {
                    placeInEmptyDoor(doors, GHOST);
                }
            }
        }
        return doors;
    }

    static void placeInEmptyDoor(int[] doors, int monster) {
        int spot = random.nextInt(3);
        while (doors[spot] != SAFE) {
            spot = random.nextInt(3);
        }
        doors[spot] = monster;
    }

    static String openDoor(int doorType, int doorNumber) {
        String message = "";

        if (doorType == SAFE) {
            int reward = 8 + floor + random.nextInt(5);
            candyCorn = candyCorn + reward;
            message = "DOOR " + doorNumber + " WAS SAFE! [+" + reward + " CANDY CORN]";

        } else if (doorType == GHOST) {
            if (ghostShield) {
                ghostShield = false;
                message = "YOU FOUND A GHOST [BLOCKED BY GHOST POTION]";
            } else {
                hearts = hearts - 1;
                message = "YOU FOUND A GHOST [-1 HEARTS]";
            }

        } else {
            hearts = hearts - 2;
            message = "YOU FOUND A VAMPIRE [-2 HEARTS]";
        }

        if (hearts < 0) {
            hearts = 0;
        }
        return message;
    }

    static int randomDoor(int[] doors, boolean wantSafe) {
        int d = random.nextInt(3);
        while ((doors[d] == SAFE) != wantSafe) {
            d = random.nextInt(3);
        }
        return d;
    }

    static String boltsHint(int[] doors) {
        boolean lying = random.nextInt(100) < 30;
        int pointed;
        if (lying) {
            pointed = randomDoor(doors, false);
        } else {
            pointed = randomDoor(doors, true);
        }
        return "BOLT SAYS: DOOR " + (pointed + 1) + " IS SAFE! (he might be lying...)";
    }

    static void stopShop(int tier) {
        int[] stock = new int[4];
        boolean hasSomething = false;
        for (int i = 0; i < 4; i++) {
            if (random.nextInt(100) < appearChance[i]) {
                stock[i] = 1 + random.nextInt(maxStock[i]);
                hasSomething = true;
            }
        }
        if (!hasSomething) {
            stock[1] = 1;
        }

        String notice = "";
        boolean shopping = true;
        while (shopping) {
            clearScreen();
            System.out.println("STOP SHOP || CANDY CORN: " + candyCorn);
            System.out.println("HEARTS: " + hearts + "/" + MAX_HEARTS);
            System.out.println();
            System.out.println("AVAILABLE STOCK");
            for (int i = 0; i < 4; i++) {
                String status;
                if (stock[i] > 0) {
                    status = "[STOCK AVAILABLE] x" + stock[i];
                } else {
                    status = "[OUT OF STOCK]";
                }
                System.out.println("[" + (i + 1) + "] " + itemNames[i] + " - " + getPrice(i, tier)
                        + " CANDY CORN " + status);
            }
            System.out.println("[0] LEAVE SHOP");
            System.out.println();
            if (!notice.equals("")) {
                System.out.println(">> " + notice);
                System.out.println();
                notice = "";
            }

            String choice = ask("Buy which item? ");
            if (choice.equals("0")) {
                shopping = false;
            } else if (choice.equals("1") || choice.equals("2") || choice.equals("3") || choice.equals("4")) {
                int item = Integer.parseInt(choice) - 1;
                int price = getPrice(item, tier);
                if (stock[item] == 0) {
                    notice = itemNames[item] + " is out of stock!";
                } else if (candyCorn < price) {
                    notice = "Not enough Candy Corn! You need " + price + ".";
                } else {
                    candyCorn = candyCorn - price;
                    stock[item]--;
                    itemCount[item]++;
                    notice = "Bought 1 " + itemNames[item] + " for " + price + " Candy Corn.";
                }
            } else {
                notice = "Invalid choice. Type 1-4 to buy, or 0 to leave.";
            }
        }
    }

    static int getPrice(int item, int tier) {
        return basePrice[item] + basePrice[item] * (tier - 1) / 10;
    }

    static void gameOver(String title, String message) {
        clearScreen();
        if (!message.equals("")) {
            System.out.println(message);
            System.out.println();
        }
        System.out.println(title);
        System.out.println("FLOOR REACHED: " + floor);
        System.out.println("CANDY CORN: " + candyCorn);
        System.out.println("HEARTS LEFT: " + hearts);
        System.out.println();

        String name = ask("Enter your name for the leaderboard: ");
        name = name.replace(",", "");
        if (name.length() > 12) {
            name = name.substring(0, 12);
        }
        if (name.equals("")) {
            name = "PLAYER";
        }

        saveScore(name);
        ask("Press ENTER to go back to the menu...");
    }

    static void saveScore(String name) {
        try {
            FileWriter writer = new FileWriter(FILE_NAME, true);
            writer.write(name + "," + floor + "," + candyCorn + "," + hearts + "\n");
            writer.close();
            System.out.println("Score saved to " + FILE_NAME + "!");
        } catch (IOException e) {
            System.out.println("Could not save your score.");
        }
    }

    static void leaderboardMenu() {
        boolean inMenu = true;
        while (inMenu) {
            clearScreen();
            System.out.println("LEADERBOARDS");
            System.out.println();
            System.out.println("FLOOR [1]");
            System.out.println("CURRENCY [2]");
            System.out.println("HEARTS LEFT [3]");
            System.out.println("BACK [0]");
            System.out.println();

            String choice = ask("> ");
            if (choice.equals("0")) {
                inMenu = false;
            } else if (choice.equals("1") || choice.equals("2") || choice.equals("3")) {
                showLeaderboard(Integer.parseInt(choice));
            }
        }
    }

    static void showLeaderboard(int mode) {
        loadScores(mode);
        sortScores();

        String title = "FLOOR";
        if (mode == 2) {
            title = "CURRENCY";
        } else if (mode == 3) {
            title = "HEARTS LEFT";
        }

        clearScreen();
        System.out.println("LEADERBOARDS [" + title + "]");
        System.out.println();
        if (boardSize == 0) {
            System.out.println("No scores yet. Be the first!");
        }
        for (int i = 0; i < boardSize && i < 10; i++) {
            System.out.println("[RANK " + (i + 1) + "] " + boardNames[i] + ": " + boardValues[i]);
        }
        System.out.println();
        ask("Press ENTER to go back...");
    }


    static void loadScores(int mode) {
        boardSize = 0;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
            String line = reader.readLine();
            while (line != null && boardSize < 500) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    boardNames[boardSize] = parts[0];
                    boardValues[boardSize] = Integer.parseInt(parts[mode].trim());
                    boardSize++;
                }
                line = reader.readLine();
            }
            reader.close();
        } catch (IOException e) {
        } catch (NumberFormatException e) {
        }
    }

    static void sortScores() {
        for (int i = 0; i < boardSize - 1; i++) {
            for (int j = 0; j < boardSize - 1 - i; j++) {
                if (boardValues[j] < boardValues[j + 1]) {
                    int tempValue = boardValues[j];
                    boardValues[j] = boardValues[j + 1];
                    boardValues[j + 1] = tempValue;

                    String tempName = boardNames[j];
                    boardNames[j] = boardNames[j + 1];
                    boardNames[j + 1] = tempName;
                }
            }
        }
    }

    static String ask(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
