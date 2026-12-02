//모든 스토리 노드의 모체가 되는 스토리 노드의 추상 클래스임
public abstract class StoryNode {
    public String title;
    //인스턴스로는 타이틀명과 입력 보조도구 2개
    public InputHelper input;

    //생성자
    public StoryNode(String title, InputHelper input) {
        this.title = title;
        this.input = input;
    }

    // 씬 실행 진입점 (다음 이동할 노드 반환, 종료 시 null)
    public abstract StoryNode play(GameCharacter player);

    // 상황/대사 출력
    public abstract void printStory(GameCharacter player);

    // 선택지 결과 처리 및 다음 노드 결정
    public abstract StoryNode handleChoice(GameCharacter player, int choice);

    // 모든 장면에서 공통으로 사용하는 게임 오버 처리.
    protected StoryNode gameOver(GameCharacter player, String reason)
    {
        System.out.println();
        System.out.println(reason);
        System.out.println("  [GAME OVER] 당신은 던전에서 쓰러졌다.");
        return null;
    }

    protected void pause(long milliseconds)
    {
        try
        {
            Thread.sleep(milliseconds);
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }
}
