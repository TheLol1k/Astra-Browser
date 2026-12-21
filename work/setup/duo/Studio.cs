using System;
using System.IO;
using System.IO.Compression;
using System.Collections.Generic;
using System.Linq;
using System.Reflection;
using System.Text;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;
using System.Windows.Media.Imaging;
using System.Windows.Markup;
using System.Windows.Shapes;
using System.Windows.Threading;
using System.Windows.Input;
using System.Threading;
using System.Threading.Tasks;
using System.Diagnostics;
using System.Security.Cryptography;
using Microsoft.Win32;
using P=System.IO.Path;
using B=System.Windows.Controls.Button;
using Brush=System.Windows.Media.Brush;
[assembly:AssemblyTitle("Astra Setup")]
[assembly:AssemblyProduct("Astra Browser")]
[assembly:AssemblyVersion("2.0.0.0")]
class Setup {
 static readonly Assembly app=Assembly.GetExecutingAssembly();
 static string local=Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData);
  static string root=P.Combine(local,"Programs"),product,dest;
 static string[] titles={"Astra Browser","Astra Lite","Обе версии"};
 static string[] hints={"Красивый браузер с средним потреблением ОЗУ","Облегчённая версия с маленьким потреблением ОЗУ","Два браузера с отдельными профилями"};
 static int[] sizes={309,331,640};
 static int choice,part,completed;
 static string[] Selected(){return choice==2?titles.Take(2).ToArray():new[]{titles[choice]};}
 static void Choose(int n){
  choice=n;
  var items=E<StackPanel>("editions");
  for(int i=0;i<items.Children.Count;i++){
   bool on=i==n;
   var box=(Border)((B)items.Children[i]).Content;
   box.BorderBrush=Paint(on?shades[theme]:"#393952");
   box.Background=Paint(on?"#31"+shades[theme].Substring(1):"#14152C");
   var dot=(Border)((Grid)box.Child).Children[0];
   dot.BorderBrush=Paint(on?shades[theme]:"#888BAE");
   ((Border)dot.Child).Background=Paint(on?shades[theme]:"Transparent");
  }
  Label("foot","Windows x64     ·     "+sizes[n]+" МБ на диске");
  Label("actionText",n==2?"Установить обе версии":"Установить "+titles[n]);
  ShowPath();
 }
 static void Editions(){
  for(int i=0;i<3;i++){
   int idx=i;
   var row=new Grid();
   row.Children.Add(new Border{HorizontalAlignment=HorizontalAlignment.Left,VerticalAlignment=VerticalAlignment.Center,Width=18,Height=18,BorderThickness=new Thickness(1.5),CornerRadius=new CornerRadius(10),Padding=new Thickness(3),Child=new Border{CornerRadius=new CornerRadius(8)}});
   var text=new StackPanel{Margin=new Thickness(31,0,0,0),VerticalAlignment=VerticalAlignment.Center};
   text.Children.Add(new TextBlock{Text=titles[i],FontWeight=FontWeights.SemiBold,Foreground=Brushes.White,FontSize=15});
   text.Children.Add(new TextBlock{Text=hints[i],Width=i==2?285:238,HorizontalAlignment=HorizontalAlignment.Left,TextWrapping=TextWrapping.Wrap,Foreground=Paint("#C2C5E1"),FontSize=12});
   row.Children.Add(text);
   var btn=new B{Width=344,Height=i==2?46:61,Margin=new Thickness(0,0,0,4),Padding=new Thickness(0),BorderThickness=new Thickness(0),HorizontalAlignment=HorizontalAlignment.Left,Content=new Border{Width=342,Height=i==2?45:60,CornerRadius=new CornerRadius(13),Padding=new Thickness(13,0,0,0),BorderThickness=new Thickness(1),Child=row}};
   System.Windows.Automation.AutomationProperties.SetName(btn,titles[i]);
   btn.Click+=(s,e)=>Choose(idx);
   E<StackPanel>("editions").Children.Add(btn);
  }
 }
 static void ShowPath(){
  string path=choice==2?root:P.Combine(root,titles[choice]);
  Label("location",path);
  string all=String.Join(Environment.NewLine,Selected().Select(n=>P.Combine(root,n)));
  E<B>("folder").ToolTip=all;E<TextBlock>("foot").ToolTip=all;
 }
 static void Install(){
  completed=0;part=0;
  var list=Selected();
  foreach(string name in list){
    var target=P.Combine(root,name);
    if(Directory.Exists(target)&&Directory.EnumerateFileSystemEntries(target).Any()&&!File.Exists(P.Combine(target,name+".exe")))
      throw new Exception("Папка "+name+" занята другими файлами.");
  }
  if(new DriveInfo(P.GetPathRoot(root)).AvailableFreeSpace<(sizes[choice]+20L)*1048576)throw new Exception("Недостаточно места. Требуется "+(sizes[choice]+20)+" МБ.");
  foreach(string name in list){
    product=name;dest=P.Combine(root,name);part=completed;
    InstallOne();completed++;
  }
 }

 static bool test=false,desktop=true,done=false;
 static volatile bool running,commit,cancel;
 static Grid ui;
 static Window window;
 static int theme=0;
 static string[] shades={"#bda4ff","#81c9ff","#69e7da","#97e79b","#ffda7c","#ffa27e","#ff9eca","#e1e6f4"};
 static string[] names={"Ирис","Небо","Мята","Лайм","Мёд","Коралл","Роза","Лёд"};
 static T E<T>(string id) where T:class{return ui.FindName(id) as T;}
 static void Label(string id,string text){E<TextBlock>(id).Text=text;}
 static void Visible(string id,bool v){E<FrameworkElement>(id).Visibility=v?Visibility.Visible:Visibility.Collapsed;}
 static Brush Paint(string s){return (Brush)new BrushConverter().ConvertFromString(s);}
 static void Pick(int i){
  theme=i;Choose(choice);Label("colorName","Цвет браузера · "+names[i]);E<TextBlock>("colorName").Foreground=Paint(shades[i]);
  var c=E<StackPanel>("colors");
  for(int j=0;j<c.Children.Count;j++){
    var border=(Border)((B)c.Children[j]).Content;
    border.BorderBrush=Paint(i==j?shades[j]:"#00000000");
    ((TextBlock)((Border)border.Child).Child).Text=i==j?"✓":"";
  }
  E<B>("action").Background=new LinearGradientBrush(((SolidColorBrush)Paint(shades[i])).Color,Color.FromRgb(170,222,255),0);
  E<TextBlock>("caption").Foreground=Paint(shades[i]);
  E<Border>("bar").Background=Paint(shades[i]);
 }
 static void Orbit(double t){
  double a=t*Math.PI*2,x=203*Math.Cos(a),y=61*Math.Sin(a);
  E<Canvas>("orb").RenderTransform=new TranslateTransform(.92718*x+.37461*y,.92718*y-.37461*x);
 }
 static void Build(){
  using(var s=app.GetManifestResourceStream("window.xaml"))ui=(Grid)XamlReader.Load(s);
  var rand=new Random(771);
  var stars=E<Canvas>("stars");
  for(int i=0;i<285;i++){
    double x=rand.Next(30,940),y=rand.Next(0,535),r=rand.NextDouble()*1.8+.6;
    if(x<460&&y>65&&y<492)continue;
    var dot=new Ellipse{Width=r,Height=r,Fill=Brushes.White,Opacity=.14+rand.NextDouble()*.62};
    Canvas.SetLeft(dot,x);Canvas.SetTop(dot,y);stars.Children.Add(dot);
  }
  foreach(var pt in new Point[]{new Point(511,143),new Point(801,95),new Point(855,322),new Point(579,369),new Point(405,64)}){
   var star=new System.Windows.Shapes.Path{Data=Geometry.Parse("M0,-8 Q1,-1 7,0 Q1,1 0,8 Q-1,1 -7,0 Q-1,-1 0,-8"),Fill=Paint("#D7E8FF")};
   Canvas.SetLeft(star,pt.X);Canvas.SetTop(star,pt.Y);stars.Children.Add(star);
  }
  for(int i=0;i<8;i++){
   int idx=i;
   var circle=new Border{Background=Paint(shades[i]),CornerRadius=new CornerRadius(14),Child=new TextBlock{Foreground=Paint("#121326"),FontWeight=FontWeights.Bold,TextAlignment=TextAlignment.Center,VerticalAlignment=VerticalAlignment.Center,FontSize=15}};
   var b=new B{Width=42,Height=42,ToolTip=names[i],Content=new Border{Width=36,Height=36,Padding=new Thickness(3),BorderThickness=new Thickness(1.5),CornerRadius=new CornerRadius(18),Child=circle}};
   System.Windows.Automation.AutomationProperties.SetName(b,names[i]);
   b.Click+=(s,e)=>Pick(idx);
   E<StackPanel>("colors").Children.Add(b);
  }
  Editions();Pick(0);Orbit(.91);
  E<B>("more").Click+=(s,e)=>Page(!expanded,SystemParameters.ClientAreaAnimation);
  E<B>("folder").Click+=(s,e)=>{
   using(var dlg=new System.Windows.Forms.FolderBrowserDialog()){
    dlg.Description="Выберите общую папку. Для каждого браузера будет создана отдельная подпапка.";
    dlg.SelectedPath=root;
    if(dlg.ShowDialog()!=System.Windows.Forms.DialogResult.OK)return;
    var next=dlg.SelectedPath;
    if(titles.Take(2).Contains(P.GetFileName(next),StringComparer.OrdinalIgnoreCase))next=P.GetDirectoryName(next);
    if(String.Equals(next,local,StringComparison.OrdinalIgnoreCase)||titles.Take(2).Any(n=>(next+"\\x").StartsWith(P.Combine(local,n)+"\\",StringComparison.OrdinalIgnoreCase))){
      MessageBox.Show("Выберите папку вне профилей Astra.");return;
    }
    root=next;ShowPath();
   }
  };
 } static bool expanded,manual;
 static void Page(bool open,bool animate){
  expanded=open;
  E<Canvas>("intro").IsEnabled=!open;E<Canvas>("options").IsEnabled=open;
  Label("moreText",open?"Свернуть":"Дополнительно");
  var shift=E<Canvas>("pages").RenderTransform;
  var turn=E<System.Windows.Shapes.Path>("chevron").RenderTransform;
  Slide(shift,TranslateTransform.YProperty,open?-304:0,animate);
  Slide(turn,RotateTransform.AngleProperty,open?180:0,animate);
 }
 static void Slide(Transform t,DependencyProperty p,double end,bool animate){
  double start=(double)t.GetValue(p);t.BeginAnimation(p,null);t.SetValue(p,end);
  if(animate)t.BeginAnimation(p,new System.Windows.Media.Animation.DoubleAnimation(start,end,TimeSpan.FromMilliseconds(390)){
    EasingFunction=new System.Windows.Media.Animation.CubicEase{EasingMode=System.Windows.Media.Animation.EasingMode.EaseInOut},
    FillBehavior=System.Windows.Media.Animation.FillBehavior.Stop});
 }
 static bool Pin(string product){
  try{
   dynamic shell=Activator.CreateInstance(Type.GetTypeFromProgID("Shell.Application"));
   dynamic folder=shell.NameSpace(Environment.GetFolderPath(Environment.SpecialFolder.Programs));
   dynamic link=folder.ParseName(product+".lnk");
   foreach(dynamic verb in link.Verbs()){
    string name=((string)verb.Name).Replace("&","").Trim().ToLowerInvariant();
    if(name=="unpin from taskbar"||name=="открепить от панели задач")return true;
    if(name=="pin to taskbar"||name=="закрепить на панели задач"){verb.DoIt();return true;}
   }
  }catch{}
  return false;
 }
 static int previous=-1;
 static void Progress(int n,string msg){
  if(choice==2)n=(100*part+n)/2;msg=product+" · "+msg; if(previous==n)return;previous=n;
  Action render=()=>{Label("step",msg);Label("percent",n+" %");E<Border>("bar").Width=3.44*n;Orbit(.75+n*.01);};
  if(window==null)render();else window.Dispatcher.BeginInvoke(render);
 }
 static void Guard(){if(cancel)throw new OperationCanceledException();}
 static void Link(string folder){
   dynamic shell=Activator.CreateInstance(Type.GetTypeFromProgID("WScript.Shell"));
   dynamic link=shell.CreateShortcut(P.Combine(folder,product+".lnk"));
   link.TargetPath=P.Combine(dest,product+".exe");link.WorkingDirectory=dest;
   link.IconLocation=P.Combine(dest,"Astra.ico")+",0";link.Description=product;link.Save();
 }
 static void Register(long total){
  using(var k=Registry.CurrentUser.CreateSubKey(@"Software\Microsoft\Windows\CurrentVersion\Uninstall\"+product.Replace(" ",""))){
   k.SetValue("DisplayName",product);k.SetValue("InstallLocation",dest);k.SetValue("DisplayVersion","1.0");
   k.SetValue("DisplayIcon",P.Combine(dest,"Astra.ico"));
   k.SetValue("UninstallString","\""+P.Combine(dest,"Uninstall.exe")+"\"");
   k.SetValue("NoRepair",1);k.SetValue("NoModify",1);k.SetValue("EstimatedSize",(int)(total/1024));
  }
  Link(Environment.GetFolderPath(Environment.SpecialFolder.Programs));
  if(desktop)Link(Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory));
 }
 static void InstallOne(){
  if(!Environment.Is64BitOperatingSystem)throw new Exception("Для установки требуется Windows x64.");
  string parent=P.GetDirectoryName(dest);
  Directory.CreateDirectory(parent);
  string stage=P.Combine(parent,"Astra-stage-"+Guid.NewGuid().ToString("N"));
  Directory.CreateDirectory(stage);
  bool preserve=false;
  try{
   var paths=new List<string>();long total=0;
   bool lite=product==titles[1];using(var stream=app.GetManifestResourceStream(lite?"lite.zip":"browser.zip")){
    Progress(1,"Проверка пакета");
    using(var sha=SHA256.Create()){
      string hash=BitConverter.ToString(sha.ComputeHash(stream)).Replace("-","");
      if(hash!=(lite?"LITEHASH":"HASHHERE"))throw new Exception("Файл повреждён. Скачайте установщик заново.");
    }
    stream.Position=0;Guard();
    using(var zip=new ZipArchive(stream,ZipArchiveMode.Read)){
      total=zip.Entries.Sum(e=>e.Length);
      if(new DriveInfo(P.GetPathRoot(parent)).AvailableFreeSpace<total+16777216)throw new Exception("Недостаточно места на диске.");
      long count=0;var buffer=new byte[131072];
      foreach(var entry in zip.Entries){if(String.IsNullOrEmpty(entry.Name))continue;
        string path=entry.FullName.Replace('/','\\');
        string file=P.GetFullPath(P.Combine(stage,path));
        if(!file.StartsWith(stage+"\\",StringComparison.OrdinalIgnoreCase))throw new InvalidDataException();
        Directory.CreateDirectory(P.GetDirectoryName(file));paths.Add(path);
        using(var input=entry.Open())using(var output=File.Create(file)){
         int n;while((n=input.Read(buffer,0,buffer.Length))>0){Guard();output.Write(buffer,0,n);count+=n;Progress(5+(int)(89*count/total),"Распаковка браузера");}
         if(output.Length!=entry.Length)throw new InvalidDataException();
        }
      }
    }
   }
   Progress(95,"Настройка оформления");
   var utf=new UTF8Encoding(false);
   string css=P.Combine(stage,"appearance.js");
   File.WriteAllText(css,"try{if(localStorage.getItem('astraColor')===null)localStorage.setItem('astraColor','"+theme+"')}catch{}\n"+File.ReadAllText(css),utf);
   if(!lite)File.AppendAllText(P.Combine(stage,@"engine\defaults\pref\astra.js"),"\npref(\"astra.appearance.accent\","+theme+");\n",utf);
   Guard();commit=true;if(!test)window.Dispatcher.BeginInvoke(new Action(()=>Label("actionText","Завершаем установку…")));
   Progress(97,"Установка файлов");
   if(!Directory.Exists(dest)){Directory.Move(stage,dest);}
   else{
     if(!File.Exists(P.Combine(dest,product+".exe"))&&Directory.EnumerateFileSystemEntries(dest).Any())throw new Exception("Папка установки занята другими файлами.");
     var moved=new List<string>();var backup=P.Combine(stage,"backup");
     try{
       foreach(string rel in paths){
         string target=P.Combine(dest,rel),old=P.Combine(backup,rel),fresh=P.Combine(stage,rel);
         Directory.CreateDirectory(P.GetDirectoryName(target));
         if(File.Exists(target)){Directory.CreateDirectory(P.GetDirectoryName(old));File.Replace(fresh,target,old);}
         else File.Move(fresh,target);
         moved.Add(rel);
       }
     }catch{
       preserve=true;
       moved.Reverse();
       foreach(string rel in moved){
         string target=P.Combine(dest,rel),old=P.Combine(backup,rel);
         if(File.Exists(old))File.Replace(old,target,null);else File.Delete(target);
       }
       preserve=false;throw;
     }
   }
   Progress(99,"Создание ярлыков");
   if(!test)Register(total);
   Progress(100,"Готово");
  }finally{if(!preserve&&Directory.Exists(stage)){try{Directory.Delete(stage,true);}catch{}}}
 }
 static void Busy(){Page(false,false);Visible("chooser",false);Visible("heading",true);Visible("caption",true);Visible("body",true);
  Visible("colors",false);Visible("colorName",false);Visible("more",false);Visible("progress",true);
  Label("caption","У С Т А Н О В К А");Label("heading","Устанавливаем");Label("body","Файлы уже в установщике. Подключение\nк интернету не требуется.");Label("actionText","Отменить");Visible("arrow",false);Visible("cross",true);Label("foot","Профиль и закладки сохранятся.");
 }
 static void Finish(){
  Visible("progress",false);Label("caption","Г О Т О В О");Label("heading","Всё готово");Label("body",choice==2?"Astra Browser и Astra Lite установлены.\nУ каждой версии свой профиль.":product+" установлен.\nОформление можно изменить на главной.");Label("actionText",choice==2?"Открыть обе версии":"Открыть "+product);Visible("cross",false);Visible("arrow",true);Label("foot","Проверяйте обновления вручную.");
  Visible("colors",false);Visible("colorName",false);Visible("more",false);Visible("badge",true);if(manual)Label("body","Открой Astra и нажми правой кнопкой на значок браузера на панели задач. Выбери «Закрепить на панели задач».");
 }
 static async void ActionClick(object sender,RoutedEventArgs e){
  if(done){try{foreach(var name in Selected())Process.Start(P.Combine(root,name,name+".exe"));window.Close();}catch(Exception ex){MessageBox.Show(ex.Message);}return;}
  if(running){if(!commit){cancel=true;Label("actionText","Отмена…");}return;}
  desktop=E<CheckBox>("shortcut").IsChecked==true;
  running=true;cancel=false;commit=false;previous=-1;Busy();
  try{await Task.Run((Action)Install);done=true;manual=false;if(E<CheckBox>("pin").IsChecked==true)foreach(string n in Selected())if(!Pin(n))manual=true;Finish();}
  catch(OperationCanceledException){running=false;window.Close();}
  catch(Exception ex){
   Visible("progress",false);Label("heading","Не получилось");Label("body",ex is IOException||ex is UnauthorizedAccessException?"Закройте все окна установленной Astra и проверьте доступ к папке установки.":ex.Message);
   if(completed>0)Label("body","Astra Browser установлен. Не удалось установить Lite. Закрой Lite и повтори установку.");Visible("more",true);Label("actionText","Повторить");Visible("cross",false);Visible("arrow",true);Label("foot","Наведите сюда для просмотра пути установки.");E<TextBlock>("foot").ToolTip=dest;
  }finally{running=false;commit=false;}
 }
#if PREVIEW
 static void Save(string name){
  ui.Measure(new Size(920,550));ui.Arrange(new Rect(0,0,920,550));ui.UpdateLayout();
  var bmp=new RenderTargetBitmap(920,550,96,96,PixelFormats.Pbgra32);bmp.Render(ui);
  var png=new PngBitmapEncoder();png.Frames.Add(BitmapFrame.Create(bmp));using(var f=File.Create(name+".png"))png.Save(f);
 }
#endif
 [STAThread] static int Main(string[] args){
  try{
   Build();
#if PREVIEW
   Save("welcome");Choose(1);Save("lite");Choose(2);Save("both");product=titles[1];part=1;Page(true,false);Save("advanced");Page(false,false);Pick(2);Busy();Progress(67,"Распаковка браузера");Save("progress");Finish();Save("finish");return 0;
#else
   if(args.Length==2&&args[0]=="--verify"){
    test=true;Choose(Int32.Parse(args[1]));root=P.Combine(P.GetDirectoryName(app.Location),"Проверка "+choice+" "+Guid.NewGuid().ToString("N").Substring(0,8));theme=2;Install();return 0;
   }
   using(var mutex=new Mutex(false,@"Local\AstraBrowserStudioSetup")){
   if(!mutex.WaitOne(0))return 1;
   double scale=Math.Min(1,Math.Min((SystemParameters.WorkArea.Width-24)/920,(SystemParameters.WorkArea.Height-24)/550));
   window=new Window{Title="Astra Setup",Width=920*scale,Height=550*scale,WindowStyle=WindowStyle.None,AllowsTransparency=true,Background=Brushes.Transparent,ResizeMode=ResizeMode.NoResize,WindowStartupLocation=WindowStartupLocation.CenterScreen,Content=new Viewbox{Child=ui}};
   window.MouseLeftButtonDown+=(s,e)=>{if(e.ButtonState==MouseButtonState.Pressed)window.DragMove();};
   E<B>("min").Click+=(s,e)=>window.WindowState=WindowState.Minimized;
   E<B>("close").Click+=(s,e)=>window.Close();
   window.Closing+=(s,e)=>{if(running){e.Cancel=true;if(!commit){cancel=true;Label("actionText","Отмена…");}}};
   window.KeyDown+=(s,e)=>{if(e.Key==Key.Escape)window.Close();};
   E<B>("action").Click+=ActionClick;
   var timer=new DispatcherTimer{Interval=TimeSpan.FromMilliseconds(33)};var sw=Stopwatch.StartNew();
   timer.Tick+=(s,e)=>{if(window.WindowState==WindowState.Minimized)return;double t=sw.Elapsed.TotalSeconds;if(!running)Orbit(.91+t/26);E<Canvas>("gem").RenderTransform=new TranslateTransform(0,4*Math.Sin(t*1.35));};
   if(SystemParameters.ClientAreaAnimation)timer.Start();
   window.ShowDialog();timer.Stop();return 0;
   }
#endif
  }catch(Exception ex){
#if PREVIEW
   Console.WriteLine(ex.ToString());
#else
   if(args.Length==0)MessageBox.Show(ex.Message,"Astra Setup");else if(test)Console.Error.WriteLine(ex);
#endif
   return 2;
  }
 }
}











