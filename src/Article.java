public class Article {
    private String articleId;
    private String author;
    private String publicationDate;
    private String category;
    private String section;
    private String url;
    private String headline;
    private String description;
    private String keywords;
    private String secondHeadLine;
    private String text;
    //test

    public Article(String articleId,String author,String publicationDate, String category, String section, String url, String headline, String description,String keywords, String secondHeadLine, String text){
        this.articleId = articleId;
        this.author = author;
        this.publicationDate = publicationDate;
        this.category = category;
        this.section = section;
        this.url = url;
        this.headline = headline;
        this.description = description;
        this.keywords = keywords;
        this.secondHeadLine= secondHeadLine;
        this.text=text;
    }
    public String getArticleId(){
        return articleId;
    }
    public String getAuthor(){
        return author;
    }
    public String getPublicationDate(){
        return publicationDate;
    }
    public String getCategory(){
        return category;
    }
    public String getSection(){
        return section;
    }
    public String getUrl(){
        return url;
    }
    public String getHeadline(){
        return headline;
    }
    public String getDescription(){
        return description;
    }
    public void setArticleId(){
        this.articleId = articleId;
    }
    public void setAuthor(){
        this.author = author;
    }
    public void setPublicationDate(){
        this.publicationDate = publicationDate;
    }
    public void setCategory(){
        this.category = category;
    }
    public void setSection(){
        this.section = section;
    }
    public void setUrl(){
        this.url = url;
    }
    public void setHeadline(){
        this.headline = headline;
    }
    public void setDescription(){
        this.description = description;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getSecondHeadLine() {
        return secondHeadLine;
    }

    public void setSecondHeadLine(String secondHeadLine) {
        this.secondHeadLine = secondHeadLine;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void displayArticle(){
        System.out.println("ID:"+articleId);
        System.out.println("HeadLine:"+headline);
        System.out.println("Author:"+author);
        System.out.println("publicationDate:"+publicationDate);
        System.out.println("category"+category+"/"+section);
        System.out.println("url:"+url);
        System.out.println("description:"+description);


    }
}
