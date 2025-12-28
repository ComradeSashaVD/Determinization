import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static List<Object> createNewState(List<List<String>> DFA, Set<String> new_states, int i) {
        // 1. Удаляем из new_states состояние, которое мы хотим добавить
        new_states.remove(DFA.get(i).get(0));

        // 2. Добавляем переходы для нового состояния "по его буквам"
        String stateName = DFA.get(i).get(0);

        for (char stChar: stateName.toCharArray()){
            String st = String.valueOf(stChar);

            // Лямбда для поиска переходов текущей "буквы" (старого состояния)
            String finalSt = st;
            List<List<String>> state = DFA.stream()
                    .filter(x -> x.get(0).equals(finalSt) ||
                            x.get(0).equals(">" + finalSt) ||
                            x.get(0).equals(finalSt + "."))
                    .collect(Collectors.toList());


            if (!state.isEmpty()){

                // Делаем новое состояние завершающим, если одно
                // из его старых состояний таковым является
                if (state.get(0).get(0).contains(".") && !DFA.get(i).get(0).endsWith(".")) {
                    DFA.get(i).set(0, DFA.get(i).get(0) + ".");
                }
                // Записываем переходы для нового состояния "по его буквам"(старым состояниям)
                for (int j = 1; j < state.get(0).size(); j++) {
                    String combined = DFA.get(i).get(j) + state.get(0).get(j);
                    String sorted =  Arrays.stream(combined.split(""))
                            .distinct()
                            .sorted()
                            .collect(Collectors.joining(""));
                    DFA.get(i).set(j, sorted);
                }
                // Проверяем, не появились ли новые состояния,
                // которые нужно добавить
                for (int j = 1; j < DFA.get(i).size(); j++) {
                    String finalTransition = DFA.get(i).get(j);
                    if(finalTransition != null && !finalTransition.isEmpty()){
                        List<List<String>> lst = DFA.stream()
                                .filter(x -> x.get(0).equals(finalTransition) ||
                                        x.get(0).equals(">" + finalTransition) ||
                                        x.get(0).equals(finalTransition + "."))
                                .collect(Collectors.toList());

                        if (lst.isEmpty()) {
                            new_states.add(finalTransition);
                        }
                    }
                }
            }
        }
        return Arrays.asList(DFA, new_states);
    }

    public static void main(String[] args) throws IOException {
        String path="src/file.txt";
        List<List<String>> NKA = Files.lines(Paths.get(path)).map(x-> Arrays.asList(x.split(";")))
                .collect(Collectors.toList());

        List<List<String>> DFA = new ArrayList<>();
        DFA.add(NKA.get(0));

        Set<String> new_states = new HashSet<>();

        for (int i = 1; i < NKA.size(); i++) {
            DFA.add(NKA.get(i));
            for (int t = 1; t < DFA.get(i).size(); t++) {
                String cell = DFA.get(i).get(t);
                if (cell.contains("{")) {
                    String sorted = cell.substring(1, cell.length() - 1)
                            .split(",")
                            .length > 1 ?
                            Arrays.stream(cell.substring(1, cell.length() - 1).split(","))
                                    .sorted()
                                    .collect(Collectors.joining("")) :
                            cell.substring(1, cell.length() - 1);

                    DFA.get(i).set(t, sorted);
                    new_states.add(sorted);
                }
            }
        }

        while (new_states.size() > 0) {
            // Выбираем случайный элемент из множества new_states
            Random random = new Random();
            String randomState = new ArrayList<>(new_states).get(random.nextInt(new_states.size()));
            // Добавляем новое состояние в DFA
            DFA.add(new ArrayList<>(Arrays.asList(randomState, "", "")));

            List<Object> result = createNewState(DFA, new_states, DFA.size() - 1);
            DFA = (List<List<String>>)result.get(0);
            new_states = (Set<String>)result.get(1);

        }

        System.out.println("Final DFA: " + DFA);
    }
}