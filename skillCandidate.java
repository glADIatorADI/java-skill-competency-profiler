import java.util.ArrayList;
import java.util.Scanner;

public class skillCandidate {
    
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        MemoryDB.loadDummyData();
        
        while (true) {
            System.out.println("\n===========================================");
            System.out.println("   SKILL COMPETENCY & PROFILE SYSTEM");
            System.out.println("===========================================");
            System.out.println("1. Candidate Login");
            System.out.println("2. Recruiter Login");
            System.out.println("3. Exit Application");
            System.out.print("Enter your choice (1-3): ");
            
            String choice = scanner.nextLine();
            
            if (choice.equals("1")) {
                candidateFlow();
            } else if (choice.equals("2")) {
                recruiterFlow();
            } else if (choice.equals("3")) {
                System.out.println("Exiting System. Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // ==========================================
    // CANDIDATE FLOW
    // ==========================================
    static void candidateFlow() {
        Candidate currentCand = candidateLoginScreen();
        if (currentCand == null) return; // User chose to go back

        while (true) {
            System.out.println("\n===========================================");
            System.out.println("      WELCOME, " + currentCand.name.toUpperCase() + " | CANDIDATE");
            System.out.println("===========================================");
            System.out.println("1. View My Skill Profile");
            System.out.println("2. Take a Skill Assessment");
            System.out.println("3. Logout");
            System.out.print("Enter choice (1-3): ");
            
            String choice = scanner.nextLine();
            
            if (choice.equals("1")) {
                printProfile(currentCand);
            } else if (choice.equals("2")) {
                takeAssessment(currentCand);
            } else if (choice.equals("3")) {
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    static Candidate candidateLoginScreen() {
        System.out.println("\n===========================================");
        System.out.println("         SELECT CANDIDATE PROFILE");
        System.out.println("===========================================");
        
        for (int i = 0; i < MemoryDB.candidates.size(); i++) {
            System.out.println((i + 1) + ". " + MemoryDB.candidates.get(i).name);
        }
        int newOption = MemoryDB.candidates.size() + 1;
        System.out.println("-------------------------------------------");
        System.out.println(newOption + ". [+ CREATE NEW CANDIDATE]");
        System.out.println("0. Go Back");
        
        System.out.print("\nEnter choice: ");
        int choice;
        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return null;
        }

        if (choice == 0) return null;
        
        if (choice >= 1 && choice <= MemoryDB.candidates.size()) {
            return MemoryDB.candidates.get(choice - 1);
        } else if (choice == newOption) {
            System.out.print("Enter your name: ");
            String newName = scanner.nextLine();
            Candidate newCand = new Candidate(newOption, newName, 0, 0, 0);
            MemoryDB.candidates.add(newCand);
            System.out.println("> Welcome " + newName + "! Your skills (C++, Java, Python) have been initialized to 0.");
            return newCand;
        }
        return null;
    }

    static void printProfile(Candidate c) {
        System.out.println("\n> LOADING PROFILE FOR: " + c.name);
        System.out.println("Skills:");
        for (SkillProgress sp : c.skills) {
            System.out.printf("%-10s %s %d/5\n", sp.language, generateAsciiBar(sp.level), sp.level);
        }
        System.out.println("\nPress ENTER to return...");
        scanner.nextLine();
    }

    static String generateAsciiBar(int level) {
        String bar = "[";
        for (int i = 0; i < 5; i++) {
            if (i < level) bar += "██";
            else bar += "░░";
        }
        bar += "]";
        return bar;
    }

    static void takeAssessment(Candidate c) {
        System.out.println("\nWhich skill would you like to assess?");
        System.out.println("1. C++\n2. Java\n3. Python\n0. Go Back");
        System.out.print("Enter choice: ");
        String choice = scanner.nextLine();
        
        int skillIndex = -1;
        ArrayList<Question> bank = null;
        
        if (choice.equals("1")) { skillIndex = 0; bank = MemoryDB.cppBank; }
        else if (choice.equals("2")) { skillIndex = 1; bank = MemoryDB.javaBank; }
        else if (choice.equals("3")) { skillIndex = 2; bank = MemoryDB.pythonBank; }
        else return;

        SkillProgress sp = c.skills.get(skillIndex);
        
        int qIndex = -1;
        if (!sp.pendingQs.isEmpty()) {
            qIndex = sp.pendingQs.remove(0);
        } else if (!sp.incorrectQs.isEmpty()) {
            System.out.println("> You have seen all questions. Revisiting incorrect topics...");
            qIndex = sp.incorrectQs.remove(0);
        } else {
            System.out.println("\n> Congratulations! You have mastered " + sp.language + " and are fully prepared!");
            System.out.println("Press ENTER to return...");
            scanner.nextLine();
            return;
        }

        Question q = bank.get(qIndex);
        System.out.println("\n> STARTING " + sp.language.toUpperCase() + " ASSESSMENT...");
        System.out.println("Q: " + q.text);
        System.out.println(q.optA);
        System.out.println(q.optB);
        System.out.println(q.optC);
        System.out.print("Enter your answer (A/B/C): ");
        String answer = scanner.nextLine().toUpperCase().trim();

        if (answer.equals(q.correctAnswer)) {
            sp.level = Math.min(5, sp.level + 1);
            System.out.println("\n> CORRECT! Your " + sp.language + " skill is now " + sp.level + "/5.");
        } else {
            sp.level = Math.max(0, sp.level - 1);
            sp.incorrectQs.add(qIndex);
            System.out.println("\n> INCORRECT. Your " + sp.language + " skill dropped to " + sp.level + "/5.");
            System.out.println("> FOCUS TOPIC: " + q.hintTopic);
        }

        System.out.println("Press ENTER to return...");
        scanner.nextLine();
    }

    // ==========================================
    // RECRUITER FLOW
    // ==========================================
    static void recruiterFlow() {
        while (true) {
            System.out.println("\n===========================================");
            System.out.println("      WELCOME, ADMIN | RECRUITER");
            System.out.println("===========================================");
            System.out.println("1. View All Candidates");
            System.out.println("2. Search / Source Candidates");
            System.out.println("3. Logout");
            System.out.print("Enter choice (1-3): ");
            
            String choice = scanner.nextLine();
            
            if (choice.equals("1")) {
                for (Candidate c : MemoryDB.candidates) {
                    System.out.println("ID: " + c.id + "\t| " + c.name + 
                                       " (C++: " + c.skills.get(0).level + 
                                       ", Java: " + c.skills.get(1).level + 
                                       ", Python: " + c.skills.get(2).level + ")");
                }
            } else if (choice.equals("2")) {
                System.out.print("Enter Language to search (C++, Java, Python): ");
                String lang = scanner.nextLine();
                System.out.print("Enter minimum required level (0-5): ");
                int minLevel = Integer.parseInt(scanner.nextLine());
                
                int langIndex = -1;
                if(lang.equalsIgnoreCase("C++")) langIndex = 0;
                else if(lang.equalsIgnoreCase("Java")) langIndex = 1;
                else if(lang.equalsIgnoreCase("Python")) langIndex = 2;
                
                if (langIndex == -1) {
                    System.out.println("Unknown language.");
                    continue;
                }

                ArrayList<Candidate> matches = new ArrayList<>();
                
                for (Candidate c : MemoryDB.candidates) {
                    if (c.skills.get(langIndex).level >= minLevel) {
                        matches.add(c);
                    }
                }
                
                System.out.println("\nMATCHES FOUND:");
                System.out.println("-------------------------------------------");
                if (matches.isEmpty()) {
                    System.out.println("No candidates meet this requirement.");
                } else {
                    for (Candidate c : matches) {
                        System.out.println(c.name + " | " + lang + " Level: " + c.skills.get(langIndex).level);
                    }
                }
                System.out.println("-------------------------------------------");
            } else if (choice.equals("3")) {
                break;
            }
        }
    }
}

// ==========================================
// DATA MODELS
// ==========================================

class Question {
    String text, optA, optB, optC, correctAnswer, hintTopic;

    public Question(String text, String a, String b, String c, String correct, String hint) {
        this.text = text; this.optA = a; this.optB = b; this.optC = c;
        this.correctAnswer = correct; this.hintTopic = hint;
    }
}

class SkillProgress {
    String language;
    int level;
    ArrayList<Integer> pendingQs;   
    ArrayList<Integer> incorrectQs; 

    public SkillProgress(String language, int startingLevel) {
        this.language = language;
        this.level = startingLevel;
        this.pendingQs = new ArrayList<>();
        this.incorrectQs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            pendingQs.add(i);
        }
    }
}

class Candidate {
    int id;
    String name;
    ArrayList<SkillProgress> skills; 

    public Candidate(int id, String name, int cppLvl, int javaLvl, int pythonLvl) {
        this.id = id;
        this.name = name;
        this.skills = new ArrayList<>();
        this.skills.add(new SkillProgress("C++", cppLvl));
        this.skills.add(new SkillProgress("Java", javaLvl));
        this.skills.add(new SkillProgress("Python", pythonLvl));
    }
}

// ==========================================
// IN-MEMORY DATABASE
// ==========================================
class MemoryDB {
    public static ArrayList<Candidate> candidates = new ArrayList<>();
    public static ArrayList<Question> cppBank = new ArrayList<>();
    public static ArrayList<Question> javaBank = new ArrayList<>();
    public static ArrayList<Question> pythonBank = new ArrayList<>();

    public static void loadDummyData() {
        // Load 10 Assorted Candidates
        candidates.add(new Candidate(1, "Jyotirmoy", 4, 3, 1));
        candidates.add(new Candidate(2, "Nishi", 2, 5, 4));
        candidates.add(new Candidate(3, "Swathi", 0, 1, 2));
        candidates.add(new Candidate(4, "Rahul", 5, 5, 5));
        candidates.add(new Candidate(5, "Harish", 3, 2, 3));
        candidates.add(new Candidate(6, "Gautam", 1, 4, 4));
        candidates.add(new Candidate(7, "Astha", 2, 2, 2));
        candidates.add(new Candidate(8, "Samarth", 4, 0, 1));
        candidates.add(new Candidate(9, "Neerja", 0, 0, 5));
        candidates.add(new Candidate(10, "Harshit", 3, 4, 2));

        // Load 10 C++ Questions
        cppBank.add(new Question("Which of the following is the address operator in C++?", "A) @", "B) #", "C) &", "C", "Pointers and References"));
        cppBank.add(new Question("What is the main function return type in standard C++?", "A) void", "B) int", "C) float", "B", "Basic Syntax and Main Function"));
        cppBank.add(new Question("Which keyword is used for dynamic memory allocation?", "A) create", "B) new", "C) alloc", "B", "Dynamic Memory Management"));
        cppBank.add(new Question("What does STL stand for?", "A) Standard Template Library", "B) Simple Type Language", "C) Standard Type Library", "A", "C++ Standard Libraries"));
        cppBank.add(new Question("Which access specifier makes members accessible only within the class?", "A) public", "B) protected", "C) private", "C", "Access Modifiers / Encapsulation"));
        cppBank.add(new Question("How do you create a single line comment in C++?", "A) //", "B) /*", "C) #", "A", "Code Documentation"));
        cppBank.add(new Question("Which feature allows a class to inherit from multiple base classes?", "A) Multilevel Inheritance", "B) Multiple Inheritance", "C) Hierarchical Inheritance", "B", "OOP - Inheritance"));
        cppBank.add(new Question("What is a virtual function used for?", "A) File handling", "B) Runtime Polymorphism", "C) Memory allocation", "B", "Polymorphism and Virtual Tables"));
        cppBank.add(new Question("Which operator cannot be overloaded?", "A) +", "B) -", "C) ::", "C", "Operator Overloading"));
        cppBank.add(new Question("What is the output of `cout << (5 > 3 ? 10 : 20);`?", "A) 10", "B) 20", "C) 5", "A", "Ternary Operator"));

        // Load 10 Java Questions
        javaBank.add(new Question("What keyword is used to inherit a class in Java?", "A) implements", "B) extends", "C) inherits", "B", "OOP Inheritance"));
        javaBank.add(new Question("What is the default value of a boolean variable?", "A) true", "B) false", "C) null", "B", "Primitive Data Types"));
        javaBank.add(new Question("Which collection allows duplicate elements?", "A) Set", "B) Map", "C) List", "C", "Java Collections Framework"));
        javaBank.add(new Question("What handles memory cleanup in Java?", "A) The Programmer", "B) Garbage Collector", "C) OS", "B", "JVM & Memory Management"));
        javaBank.add(new Question("Which of these is not an access modifier in Java?", "A) protected", "B) package-private", "C) internal", "C", "Access Modifiers"));
        javaBank.add(new Question("How do you start a Thread in Java?", "A) run()", "B) start()", "C) execute()", "B", "Multithreading"));
        javaBank.add(new Question("What does the 'final' keyword do to a variable?", "A) Makes it a constant", "B) Makes it static", "C) Allows overrides", "A", "Non-access Modifiers"));
        javaBank.add(new Question("Which class is the root of the Java class hierarchy?", "A) Base", "B) Object", "C) Root", "B", "Java Core Hierarchy"));
        javaBank.add(new Question("What exception is thrown when dividing by zero?", "A) NullPointerException", "B) IOException", "C) ArithmeticException", "C", "Exception Handling"));
        javaBank.add(new Question("Which interface is used to implement a functional interface in Java 8?", "A) @Functional", "B) @FunctionalInterface", "C) @Lambda", "B", "Java 8 Streams and Lambdas"));

        // Load 10 Python Questions
        pythonBank.add(new Question("How do you define a function in Python?", "A) func()", "B) def name():", "C) function name()", "B", "Basic Syntax & Functions"));
        pythonBank.add(new Question("What data type is the result of: x = [1, 2, 3]?", "A) Tuple", "B) Set", "C) List", "C", "Data Structures"));
        pythonBank.add(new Question("Which of these is an immutable data type?", "A) List", "B) Dictionary", "C) Tuple", "C", "Mutability"));
        pythonBank.add(new Question("How do you insert an element at a specific index in a list?", "A) append()", "B) insert()", "C) push()", "B", "List Operations"));
        pythonBank.add(new Question("What is the output of print(2 ** 3)?", "A) 6", "B) 8", "C) 9", "B", "Arithmetic Operators"));
        pythonBank.add(new Question("How do you import a module in Python?", "A) include math", "B) import math", "C) require math", "B", "Modules and Packages"));
        pythonBank.add(new Question("What does the 'len()' function do?", "A) Returns length", "B) Converts to string", "C) Loops", "A", "Built-in Functions"));
        pythonBank.add(new Question("Which keyword is used for exception handling?", "A) try/except", "B) try/catch", "C) throw", "A", "Error Handling"));
        pythonBank.add(new Question("What is 'self' in Python classes?", "A) A global variable", "B) Reference to current instance", "C) Keyword for superclass", "B", "Object Oriented Python"));
        pythonBank.add(new Question("What does a lambda function do?", "A) Creates a database", "B) Creates an anonymous function", "C) Loops a list", "B", "Advanced Functions"));
    }
}
