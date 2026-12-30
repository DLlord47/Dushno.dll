package dushno.world.blocks.distribution;

import arc.math.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.Tile;
import mindustry.world.blocks.distribution.BufferedItemBridge;
import mindustry.world.blocks.distribution.StackConveyor;

import static mindustry.Vars.world;

/**
 * Stacked item bridge, taken from the old Combination mod's {@code StackBridge}
 * (package changed; syntax kept Java 8 compatible).
 */
public class StackBridge extends BufferedItemBridge{
    public float transportDelay = 2f;
    public int maxStackSize = 10;
    private int dumpSide = 0;

    public StackBridge(String name){
        super(name);
        hasItems = true;
        solid = true;
        itemCapacity = 50; // Важно для полоски заполненности в UI
    }

    public class StackBridgeBuild extends BufferedItemBridgeBuild{

        @Override
        public boolean acceptItem(Building source, Item item){
            // Используем стандартный items.total(), чтобы игра видела заполненность в UI
            return items.total() < block.itemCapacity && enabled;
        }

        @Override
        public void handleItem(Building source, Item item){
            // Складываем в стандартный инвентарь здания
            items.add(item, 1);
        }

        @Override
        public void updateTile(){
            // 1. Пересылка внутри моста (от входа к выходу)
            if(items.total() > 0 && timer.get(0, transportDelay)){
                Tile target = world.tile(link);
                if(target != null && target.build instanceof StackBridgeBuild){
                    StackBridgeBuild next = (StackBridgeBuild)target.build;
                    if(next.enabled){
                        // Выбираем первый попавшийся предмет в инвентаре
                        Item item = items.first();
                        if(item != null){
                            // Считаем, сколько можем переслать за раз
                            int amount = Math.min(items.get(item), maxStackSize);
                            amount = Math.min(amount, next.block.itemCapacity - next.items.total());

                            if(amount > 0){
                                // Перекидываем в инвентарь соседа
                                this.items.remove(item, amount);
                                next.items.add(item, amount);
                            }
                        }
                    }
                }
            }

            // 2. Выгрузка наружу
            if(items.total() > 0){
                dumpStack();
            }
        }

        protected void dumpStack(){
            Item item = items.first();
            if(item == null) return;

            int[] sides = {0, 1, 3};

            for(int i = 0; i < sides.length; i++){
                int side = sides[(dumpSide + i) % sides.length];

                int absDir = (rotation + side) % 4;
                Building target = nearby(absDir);

                if(target == null || !target.enabled) continue;

                if(target instanceof StackConveyor.StackConveyorBuild){
                    StackConveyor.StackConveyorBuild st = (StackConveyor.StackConveyorBuild)target;
                    int space = st.block.itemCapacity - st.items.total();
                    int amount = Math.min(items.get(item), maxStackSize);
                    amount = Math.min(amount, space);

                    if(amount > 0){
                        int accepted = 0;

                        for(int j = 0; j < amount; j++){
                            if(st.acceptItem(this, item)){
                                st.handleItem(this, item);
                                accepted++;
                            }else{
                                break;
                            }
                        }

                        if(accepted > 0){
                            this.items.remove(item, accepted);
                            st.noSleep();
                            dumpSide = (dumpSide + i + 1) % sides.length;
                            return;
                        }
                    }
                }else{
                    if(target.acceptItem(this, item)){
                        target.handleItem(this, item);
                        this.items.remove(item, 1);

                        dumpSide = (dumpSide + i + 1) % sides.length;
                        return;
                    }
                }
            }
        }
    }
}
