package entities;

public class Review {
	private User user;
	private String content;
	private double score;
	
	
	
	public User getUser() {
		return user;
	}
	public void setUser(User user) {
		this.user = user;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public double getScore() {
		return score;
	}
	public void setScore(double  score) {
		this.score = score;
	}

	
	
}
