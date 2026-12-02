import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            InputHelper input = new InputHelper(scanner);
            run(input);
        }
    }

    // 게임 전체의 시작 순서와 StoryNode 이동을 관리한다.
    private static void run(InputHelper input) {
        TitleScene titleScene = new TitleScene(input);

        if (!titleScene.start()) {
            System.out.println("  >> 게임을 종료합니다.");
            return;
        }

        CharacterCreateScene createScene = new CharacterCreateScene(input);
        GameCharacter player = createScene.start();
        GameState gameState = new GameState();

        System.out.printf("%n  >> [%s] %s의 미궁 탐험을 시작합니다.%n",
                player.getJob(), player.getName());

        StoryNode current = new GateIntroNode(input, gameState);
        while (current != null && player.isAlive()) {
            current = current.play(player);
        }

        if (!player.isAlive()) {
            System.out.println("\n  >> 탐험이 종료되었습니다.");
        } else {
            System.out.println("\n  >> 이야기가 끝났습니다. 플레이해주셔서 감사합니다.");
        }
    }
}
