package com.bh834.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.math.BigDecimal;
import java.math.MathContext;

public class MainActivity extends Activity {
 private TextView expressionView,resultView; private String expression=""; private boolean justEvaluated=false;
 private final int bg=Color.rgb(16,19,27),key=Color.rgb(39,46,61),accent=Color.rgb(173,255,47),white=Color.WHITE,muted=Color.rgb(155,165,181),panel=Color.rgb(27,32,44);
 private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
 @Override public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(24),dp(20),dp(18));root.setBackgroundColor(bg);
 TextView title=new TextView(this);title.setText("CALCULATOR");title.setTextColor(muted);title.setTextSize(12);title.setLetterSpacing(.18f);title.setGravity(Gravity.CENTER);root.addView(title,new LinearLayout.LayoutParams(-1,dp(42)));
 LinearLayout display=new LinearLayout(this);display.setOrientation(1);display.setGravity(Gravity.BOTTOM|Gravity.RIGHT);display.setPadding(dp(8),dp(20),dp(8),dp(22));expressionView=new TextView(this);expressionView.setTextColor(muted);expressionView.setTextSize(23);expressionView.setGravity(Gravity.RIGHT);display.addView(expressionView,new LinearLayout.LayoutParams(-1,dp(48)));resultView=new TextView(this);resultView.setText("0");resultView.setTextColor(white);resultView.setTextSize(48);resultView.setTypeface(null,Typeface.BOLD);resultView.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);display.addView(resultView,new LinearLayout.LayoutParams(-1,dp(75)));root.addView(display,new LinearLayout.LayoutParams(-1,0,1));
 String[][] rows={{"AC","±","%","÷"},{"7","8","9","×"},{"4","5","6","−"},{"1","2","3","+"},{"⌫","0",".","="}};GridLayout grid=new GridLayout(this);grid.setColumnCount(4);grid.setRowCount(5);
 for(String[] row:rows)for(String label:row){Button button=new Button(this);button.setText(label);button.setAllCaps(false);button.setTextSize(23);button.setTypeface(null,Typeface.BOLD);button.setTextColor(label.equals("=")?bg:white);button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(label.equals("=")?accent:(isOperator(label)?panel:key)));GridLayout.LayoutParams p=new GridLayout.LayoutParams();p.width=0;p.height=dp(68);p.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);p.setMargins(dp(5),dp(5),dp(5),dp(5));grid.addView(button,p);button.setOnClickListener(v->press(label));}
 root.addView(grid,new LinearLayout.LayoutParams(-1,dp(380)));setContentView(root);}
 private boolean isOperator(String s){return "÷×−+%".contains(s)||s.equals("AC")||s.equals("±")||s.equals("⌫");}
 private void press(String s){if(s.equals("AC")){expression="";resultView.setText("0");expressionView.setText("");justEvaluated=false;return;}if(s.equals("⌫")){if(!expression.isEmpty())expression=expression.substring(0,expression.length()-1);update();return;}if(s.equals("=")){calculate();return;}if(s.equals("±")){if(!expression.isEmpty()){if(expression.startsWith("-"))expression=expression.substring(1);else expression="-"+expression;}update();return;}if(justEvaluated&&"0123456789.".contains(s)){expression="";justEvaluated=false;}if(s.equals(".")){String last=expression.replaceAll(".*[+−×÷%]","");if(last.contains("."))return;if(last.isEmpty())expression+="0";}if("+−×÷%".contains(s)){if(expression.isEmpty()&&!s.equals("−"))return;if(!expression.isEmpty()&&"+−×÷%".contains(expression.substring(expression.length()-1)))expression=expression.substring(0,expression.length()-1);}expression+=s;justEvaluated=false;update();}
 private void update(){expressionView.setText(expression);if(expression.isEmpty())resultView.setText("0");}
 private void calculate(){try{double value=new Parser(expression).parse();if(!Double.isFinite(value))throw new ArithmeticException();String out=BigDecimal.valueOf(value).round(new MathContext(12)).stripTrailingZeros().toPlainString();expressionView.setText(expression+" =");resultView.setText(out);expression=out;justEvaluated=true;}catch(Exception e){Toast.makeText(this,"Invalid expression",Toast.LENGTH_SHORT).show();}}
 private static class Parser{final String s;int i=0;Parser(String s){this.s=s;}double parse(){double x=add();if(i<s.length())throw new RuntimeException();return x;}double add(){double x=mul();while(i<s.length()){char c=s.charAt(i);if(c=='+'||c=='−'){i++;double y=mul();x=c=='+'?x+y:x-y;}else break;}return x;}double mul(){double x=num();while(i<s.length()){char c=s.charAt(i);if(c=='×'||c=='÷'||c=='%'){i++;double y=num();if(c=='×')x*=y;else if(c=='÷')x/=y;else x%=y;}else break;}return x;}double num(){int start=i;if(i<s.length()&&(s.charAt(i)=='−'||s.charAt(i)=='-'))i++;while(i<s.length()&&(Character.isDigit(s.charAt(i))||s.charAt(i)=='.'))i++;if(start==i)throw new RuntimeException();return Double.parseDouble(s.substring(start,i).replace('−','-'));}}
}
