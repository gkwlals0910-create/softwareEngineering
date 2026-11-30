import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // 1. 프로그램 전체에서 공유할 Scanner 및 입력 검증 도구 생성
        Scanner scanner = new Scanner(System.in);
        InputHelper input = new InputHelper(scanner);

        // 2. Scene 객체 생성
        TitleScene titleScene = new TitleScene(input);
        CharacterCreateScene createScene = new CharacterCreateScene(input);

        // 3. 타이틀 화면 실행 (1번 선택 시 게임 진행, 2번 선택 시 종료)
        if (titleScene.start()) {
            // 4. 캐릭터 생성 Scene 실행 -> 완성된 GameCharacter 객체 반환
            GameCharacter player = createScene.start();

            StoryNode current = new GateIntroNode(input);
            while (current != null && player.isAlive()) {
                current = current.play(player);
            }
            if (!player.isAlive()) {
                System.out.println("\n  당신은 더 이상 움직일 수 없다...");
            }
        }
        else {
            System.out.println("  >> 게임을 종료합니다.");
        }

        // 5. 자원 해제
        scanner.close();
    }
}
