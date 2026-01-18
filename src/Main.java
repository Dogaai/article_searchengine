import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException{

        double[] loadFactors={0.5,0.8};
        HashMode[] hashModes={HashMode.SSF,HashMode.PAF};
        CollisionMode[] collisionModes={CollisionMode.LP,CollisionMode.DH};

        System.out.println("         Performance Test         ");

        for(double load:loadFactors){//loop for 8 combinations
            for(HashMode hashMode:hashModes){
                for(CollisionMode collisionMode:collisionModes){
                    Searching searching=new Searching(collisionMode,hashMode);//new searching object for all test combinations

                    searching.getArticle().setLoadFactor(load);//set load factors
                    searching.getIndexTable().setLoadFactor(load);
                    searching.getStopWords().setLoadFactor(load);

                    searching.loadStopWords("stop_words_en.txt");//loading files

                    searching.loadDelimiters("delimiters.txt");

                    long start_index=System.currentTimeMillis();//measuring time for loading articles
                    searching.loadArticles("CNN_Articels.csv");
                    long end_index=System.currentTimeMillis();
                    long indexing_time=end_index-start_index;

                    long index_collisions=searching.getIndexTable().getCollisionCount();//how many collusions occured

                    BufferedReader br=new BufferedReader(new FileReader("search.txt"));
                    String line;
                    long totalSearchTime=0;
                    int count=0;

                    while((line=br.readLine())!=null){
                        long s=System.nanoTime();//time while searching all
                        searching.searchByText(line);
                        long e=System.nanoTime();
                        totalSearchTime+=(e-s);
                        count++;
                    }
                    br.close();

                    double average_search=totalSearchTime/(double) count;

                    System.out.println("--------------------------------");
                    System.out.println("Load Factor= "+load);
                    System.out.println("Hash Function=" +hashMode);
                    System.out.println("Collision Mode="+collisionMode);
                    System.out.println("Indexing Time="+indexing_time+"ms");
                    System.out.println("Index Collisions="+index_collisions);
                    System.out.println("Avg Search Time(ns)="+average_search);


                }
            }
        }

        //displayin top 5 articles
        Searching searching=new Searching(CollisionMode.DH,HashMode.SSF);
        searching.getArticle().setLoadFactor(0.5);
        searching.getIndexTable().setLoadFactor(0.5);
        searching.getStopWords().setLoadFactor(0.5);
        searching.loadStopWords("stop_words_en.txt");
        //searching.loadDelimiters("delimiters.txt");
        searching.loadArticles("CNN_Articels.csv");//to be changed
        System.out.println("Articles loaded count: " + searching.getArticle().size());


        //search by text
        System.out.println("enter a search text");
        Scanner scanner = new Scanner(System.in);
        String text = scanner.nextLine();
        Article[] results=searching.searchByText(text);
        System.out.println();
        System.out.println("Top 5 articles: ");
        for (Article r : results) {
            if (r != null) {
                System.out.println(r.getArticleId() + " - " + r.getHeadline());
            }
        }

        System.out.println("\nEnter an article ID:");
        Scanner scannerID = new Scanner(System.in);
        String idInput = scannerID.nextLine().trim();

        //search by ID
        Article wanted_article = searching.searchByID(idInput);

        if (wanted_article == null) {
            System.out.println("Article not found");
        } else {
            System.out.println();
            System.out.println("      Article Details     ");
            System.out.println("ID: " + wanted_article.getArticleId());
            System.out.println("Author: " + wanted_article.getAuthor());
            System.out.println("Date: " + wanted_article.getPublicationDate());
            System.out.println("Category: " + wanted_article.getCategory());
            System.out.println("Section: " + wanted_article.getSection());
            System.out.println("URL: " + wanted_article.getUrl());
            System.out.println("Headline: " + wanted_article.getHeadline());
            System.out.println("Description: " + wanted_article.getDescription());
            System.out.println("Keywords: " + wanted_article.getKeywords());
            System.out.println("Second Headline: " + wanted_article.getSecondHeadLine());
            System.out.println("Text: " + wanted_article.getText());

        }
    }
}
