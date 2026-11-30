// 현재 구현된 스토리 노드와 이후 탐험 콘텐츠를 연결하는 프론트 컨트롤러.
public class StoryScene extends StoryNode {

    public StoryScene(InputHelper input) {
        super("DUNGEON EXPLORATION", input);
    }

    @Override
    public StoryNode play(GameCharacter player) {
        System.out.println();
        System.out.println("────────────────── [ 던전 탐험 ] ──────────────────");
        System.out.printf("  %s(%s)의 현재 HP: %d/%d%n",
                player.getName(), player.getJob(), player.getHp(), player.getMaxHp());
        System.out.println("  문지기의 시선을 뒤로한 채, 던전 깊은 곳으로 향한다.");
        System.out.println("  다음 탐험 구역은 백엔드 이벤트 노드가 연결되면 이 장면에서 이어집니다.");
        System.out.println("────────────────────────────────────────────────────");
        System.out.println("  1. 현재 게임 종료");
        input.readInt("  > 선택: ", 1, 1);
        return null;
    }

    @Override
    public void printStory(GameCharacter player) {
        // play()가 출력까지 담당하는 장면이다.
    }

    @Override
    public StoryNode handleChoice(GameCharacter player, int choice) {
        return null;
    }
}
