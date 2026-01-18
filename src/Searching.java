import java.io.BufferedReader;
import java.io.*;
import java.io.FileReader;
import java.util.regex.Pattern;

public class Searching {
    private HashTable<String, Article> article ;
    private HashTable<String, Integer> stopWords;
    private HashTable<String, HashTable<String, Integer>> indexTable ;

    private String delimitersRegex;
    private CollisionMode collisionMode;
    private HashMode hashMode;

    public Searching(CollisionMode cm,HashMode hm){
        this.collisionMode=cm;
        this.hashMode=hm;
        //initialize hash tables with fixed capacity,load factor and modes
        article=new HashTable<>(100000,0.75,cm,hm);
        stopWords=new HashTable<>(2000,0.75,cm,hm);
        indexTable=new HashTable<>(5000,0.75,cm,hm);
    }

    public Searching(){

        this(CollisionMode.LP,HashMode.SSF);//default constructor uses lineer probing and ssf
    }

    public HashTable<String, Article> getArticle(){
        return article;
    }
    public HashTable<String, Integer> getStopWords(){
        return stopWords;
    }
    public HashTable<String, HashTable<String, Integer>> getIndexTable(){
        return indexTable;
    }
    private static final String Delimiters = "[-+=" +
            " " +        //space
            "\r\n " +    //carriage return line fit
            "1234567890" + //numbers
            "’'\"" +       // apostrophe
            "(){}<>\\[\\]" + // brackets
            ":" +        // colon
            "," +        // comma
            "‒–—―" +     // dashes
            "…" +        // ellipsis
            "!" +        // exclamation mark
            "." +        // full stop/period
            "«»" +       // guillemets
            "-‐" +       // hyphen
            "?" +        // question mark
            "‘’“”" +     // quotation marks
            ";" +        // semicolon
            "/" +        // slash/stroke
            "⁄" +        // solidus
            "␠" +        // space?
            "·" +        // interpunct
            "&" +        // ampersand
            "@" +        // at sign
            "*" +        // asterisk
            "\\" +       // backslash
            "•" +        // bullet
            "^" +        // caret
            "¤¢$€£¥₩₪" + // currency
            "†‡" +       // dagger
            "°" +        // degree
            "¡" +        // inverted exclamation point
            "¿" +        // inverted question mark
            "¬" +        // negation
            "#" +        // number sign (hashtag)
            "№" +        // numero sign ()
            "%‰‱" +      // percent and related signs
            "¶" +        // pilcrow
            "′" +        // prime
            "§" +        // section sign
            "~" +        // tilde/swung dash
            "¨" +        // umlaut/diaeresis
            "_" +        // underscore/understrike
            "|¦" +       // vertical/pipe/broken bar
            "⁂" +        // asterism
            "☞" +        // index/fist
            "∴" +        // therefore sign
            "‽" +        // interrobang
            "※" +          // reference mark
            "]";


    //loads delimiters from file
    public void loadDelimiters(String file) throws IOException{

        StringBuilder stringBuilder=new StringBuilder("[");
        BufferedReader bufferedReader=new BufferedReader(new FileReader(file));
        String line;

        while((line=bufferedReader.readLine())!=null){
            line=line.trim();
            if(!line.isEmpty()){
                stringBuilder.append(Pattern.quote(line));//used to read from file
            }
        }
        bufferedReader.close();
        stringBuilder.append("]+");//to match delimiter characters
        delimitersRegex=stringBuilder.toString();
        //System.out.println("DELIMITERS REGEX = " + delimitersRegex);

    }

    public void loadStopWords(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));//reading from file
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim().toLowerCase();
            if (!line.isEmpty()) {
                stopWords.put(line, 1);//presence check
            }
        }
        br.close();

    }

    //removing double quotes from parsed parts
    private String replace(String str) {

        return str.replaceAll("^\"|\"$", "");
    }

    public void loadArticles(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line = br.readLine();
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");//splitting ignoring commas
            if (parts.length < 11) {
                continue;
            }
            String id = replace(parts[0]);
            String author = replace(parts[1].trim());
            String date = replace(parts[2]);
            String category = replace(parts[3]);
            String section = replace(parts[4]);
            String url = replace(parts[5]);
            String headline = replace(parts[6]);
            String description = replace(parts[7]);
            String keywords = replace(parts[8]);
            String secondHeadline = replace(parts[9]);
            String text = replace(parts[10]);
            Article a = new Article(id, author, date, category, section, url, headline, description, keywords, secondHeadline, text);

            article.put(id, a);//storing article object in map
            indexArticle(a);//start of index process


        }
        br.close();
    }

    private void indexArticle(Article article) {
        String text = article.getText().toLowerCase();
        //String[] words = text.split(Delimiters);
        //use loaded regex
        if(delimitersRegex==null) delimitersRegex=Delimiters;
        String[] words=text.split(delimitersRegex);

        for (String word : words) {
            word = word.trim();
            if (word.isEmpty()) {
                continue;
            }
            if (stopWords.get(word) != null) {//if it's a stop word
                continue; // ignore stop words
            }

            HashTable<String, Integer> post_list = indexTable.get(word);//inner hashtable for the word
            if (post_list == null) {//if it's new crate new hash table
                post_list = new HashTable<>(5000, 0.75, collisionMode, hashMode);
                indexTable.put(word, post_list);
            }

            Integer count = post_list.get(article.getArticleId());
            if (count == null) count = 0;//increment word count
            post_list.put(article.getArticleId(), count + 1);//uptade count
        }
    }

    //searcing directly from article using get()
    public Article searchByID(String ID) {

        return article.get(ID);
    }

    //searching by text then ranking top 5
    public Article[] searchByText(String asked){
        //String[] words = asked.toLowerCase().split(Delimiters);
        if(delimitersRegex==null) delimitersRegex=Delimiters;
        String[] words = asked.toLowerCase().split(delimitersRegex);
        HashTable<String,Integer> count = new HashTable<>(5000, 0.75, collisionMode, hashMode);//hash table to storce article ıd,score
        for(String word:words){
            word = word.trim();
            if(word.isEmpty()){
                continue;
            }

            if(stopWords.get(word)!=null) continue;//stop word filter

            HashTable<String,Integer> how_many = indexTable.get(word);
            if(how_many == null){
                continue;
            }//iterating over array
            for(int i=0;i<how_many.getCapacity();i++){
                HashEntry<String,Integer> entry = how_many.table[i];
                if(entry!=null && !entry.isDeleted()){
                    String articleId = entry.getKey();
                    int frequency = entry.getValue();
                    Integer currentScore = count.get(articleId);//summimg for score relevance
                    if(currentScore ==null){
                        currentScore =0;
                    }
                    count.put(articleId,currentScore + frequency);
                }
            }
        }
        if(count.size()==0){//no articles found
            return new Article[0];
        }
        //sorting
        int n = count.size();
        String[] id_of = new String[n];//holding ıd'S
        int[] freq_of = new int[n];//holding frequencies

        int index =0;
        for(int i =0;i<count.getCapacity();i++){
            HashEntry<String,Integer> entry = count.table[i];
            if(entry!=null && !entry.isDeleted()){
                id_of[index] = entry.getKey();
                freq_of[index] = entry.getValue();
                index++;

            }
        }
        //seleciton sort
        for(int i=0;i<n-1;i++){
            int maxIndex = i;//indec of the maximum score
            for(int j=i+1;j<n;j++){
                if(freq_of[j]>freq_of[maxIndex]){
                    maxIndex = j;
                }
            }
            //swapping scores
            int temp1 = freq_of[i];
            freq_of[i]= freq_of[maxIndex];
            freq_of[maxIndex] = temp1;
            //swapping id'S
            String tempID =id_of[i];
            id_of[i] =id_of[maxIndex];
            id_of[maxIndex]= tempID;

        }
        //finding top 5
        int maxResult = Math.min(5,n);
        Article[] results = new Article[maxResult];

        for(int i=0;i<maxResult;i++){
            results[i] = article.get(id_of[i]);//using sorted ıd's for article objects

        }
        return results;

    }

}