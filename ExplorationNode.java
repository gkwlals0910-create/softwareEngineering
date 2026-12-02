// 던전 탐험 장면의 공통 부모 클래스.
// 실제 장소별 이야기는 FireRoomNode, SporeForestNode 등이 구현한다.
public abstract class ExplorationNode extends StoryNode
{
    protected final GameState gameState;

    public ExplorationNode(String title, InputHelper input, GameState gameState)
    {
        super(title, input);

        if (gameState == null)
        {
            throw new IllegalArgumentException("gameState must not be null");
        }

        this.gameState = gameState;
    }

    // 탐험 결과로 식재료를 획득하고 점수를 누적한다.
    protected void obtainIngredient(String ingredientName, int score)
    {
        gameState.addIngredient(ingredientName, score);
        System.out.printf("  [식재료 획득] %s (+%d점)%n", ingredientName, score);
    }

    protected void printExplorationStatus(GameCharacter player)
    {
        player.printStatus();
        System.out.printf("  Food score: %d%n", gameState.getFoodScore());
    }
}
