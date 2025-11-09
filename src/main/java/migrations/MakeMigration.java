package migrations;

public class MakeMigration {
    public static void main(String[] args) {
        String message = null;

        for (int i = 0; i < args.length; i++) {
            if ((args[i].equals("-m") || args[i].equals("--message")) && i + 1 < args.length) {
                message = args[i + 1];
                break;
            }
        }

        if (message == null) {
            System.err.println("You need to pass -m or --message");
            System.exit(1);
        }

        MigrationGenerator generator = new MigrationGenerator("migrations/sql", message);
        generator.makeMigration();
    }
}
