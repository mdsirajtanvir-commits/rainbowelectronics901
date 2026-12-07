package com.rainbowelectronics.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

data class Product(val id:Int,val name:String,val bn:String,val category:String,val price:Int,val detail:String)
data class CartItem(val product:Product,val qty:Int)

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{RainbowApp()}}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RainbowApp(){
    var english by remember{mutableStateOf(false)}
    var admin by remember{mutableStateOf(false)}
    var cartOpen by remember{mutableStateOf(false)}
    var bookingOpen by remember{mutableStateOf(false)}
    var checkoutOpen by remember{mutableStateOf(false)}
    var query by remember{mutableStateOf("")}
    var category by remember{mutableStateOf("All")}
    var customer by remember{mutableStateOf("")}
    var phone by remember{mutableStateOf("")}
    var address by remember{mutableStateOf("")}
    var service by remember{mutableStateOf("CCTV Installation")}
    var note by remember{mutableStateOf("")}
    var newName by remember{mutableStateOf("")}
    var newBn by remember{mutableStateOf("")}
    var newPrice by remember{mutableStateOf("")}
    var newCat by remember{mutableStateOf("CCTV")}
    var status by remember{mutableStateOf("")}
    val products= remember { mutableStateListOf(
        Product(1,"HD CCTV Camera","এইচডি সিসিটিভি ক্যামেরা","CCTV",3500,"Indoor / Outdoor security camera"),
        Product(2,"DVR 4 Channel","৪ চ্যানেল ডিভিআর","CCTV",4800,"4-channel video recorder"),
        Product(3,"Wi-Fi Router","ওয়াই-ফাই রাউটার","Networking",2200,"Dual-band wireless router"),
        Product(4,"Network Switch 8 Port","৮ পোর্ট নেটওয়ার্ক সুইচ","Networking",1800,"8-port LAN switch"),
        Product(5,"Computer Servicing","কম্পিউটার সার্ভিসিং","Computer",800,"Diagnosis, cleaning and troubleshooting"),
        Product(6,"Windows Installation","উইন্ডোজ ইনস্টলেশন","Computer",600,"Operating system installation")
    )}
    val cart= remember{mutableStateListOf<CartItem>()}
    val total=cart.sumOf{it.product.price*it.qty}
    val purple=Color(0xFF1749B8); val navy=Color(0xFF10234B); val bg=Color(0xFFF4F7FC)
    fun tr(en:String,bn:String)=if(english)en else bn
    MaterialTheme(colorScheme=lightColorScheme(primary=purple,background=bg,surface=Color.White)){
        Scaffold(
            containerColor=bg,
            topBar={TopAppBar(title={
                Row(verticalAlignment=Alignment.CenterVertically){
                    if(runCatching{painterResource(R.drawable.rainbow_logo)}.isSuccess)
                        Image(painterResource(R.drawable.rainbow_logo),null,Modifier.size(48.dp))
                    Column{Text("Rainbow Electronics",fontWeight=FontWeight.ExtraBold);Text(tr("CCTV • Computers • Networking","সিসিটিভি • কম্পিউটার • নেটওয়ার্ক"),style=MaterialTheme.typography.labelSmall)}
                }
            },actions={
                TextButton(onClick={english=!english}){Text(if(english)"বাংলা" else "EN")}
                IconButton(onClick={cartOpen=true}){BadgedBox(badge={if(cart.isNotEmpty())Badge{Text(cart.sumOf{it.qty}.toString())}}){Icon(Icons.Default.ShoppingCart,null)}}
            },colors=TopAppBarDefaults.topAppBarColors(containerColor=Color.White))},
            bottomBar={NavigationBar(containerColor=Color.White){
                NavigationBarItem(selected=!admin,onClick={admin=false;cartOpen=false},icon={Icon(Icons.Default.Home,null)},label={Text(tr("Home","হোম"))})
                NavigationBarItem(selected=admin,onClick={admin=true;cartOpen=false},icon={Icon(Icons.Default.AdminPanelSettings,null)},label={Text(tr("Admin","অ্যাডমিন"))})
                NavigationBarItem(selected=cartOpen,onClick={cartOpen=true},icon={Icon(Icons.Default.ShoppingCart,null)},label={Text(tr("Cart","কার্ট"))})
            }}
        ){padding->
            when{
                bookingOpen->Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    Text(tr("Book a Service","সার্ভিস বুকিং"),style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
                    OutlinedTextField(customer,{customer=it},label={Text(tr("Customer name","কাস্টমারের নাম"))},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(phone,{phone=it},label={Text(tr("Mobile number","মোবাইল নম্বর"))},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone))
                    OutlinedTextField(service,{service=it},label={Text(tr("Service required","কোন সার্ভিস লাগবে"))},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(address,{address=it},label={Text(tr("Address","ঠিকানা"))},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(note,{note=it},label={Text(tr("Problem / details","সমস্যা / বিস্তারিত"))},modifier=Modifier.fillMaxWidth(),minLines=3)
                    Button(onClick={status=tr("Booking request prepared. Connect a backend to send it to the company.","বুকিং অনুরোধ তৈরি হয়েছে। কোম্পানিতে পাঠাতে সার্ভার সংযোগ প্রয়োজন।");bookingOpen=false},enabled=customer.isNotBlank()&&phone.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text(tr("Submit Booking","বুকিং জমা দিন"))}
                    TextButton(onClick={bookingOpen=false}){Text(tr("Back","ফিরে যান"))}
                }
                checkoutOpen->Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    Text(tr("Checkout","চেকআউট"),style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
                    Text("${tr("Order total","মোট বিল")}: ৳$total",style=MaterialTheme.typography.titleLarge)
                    OutlinedTextField(customer,{customer=it},label={Text(tr("Customer name","কাস্টমারের নাম"))},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(phone,{phone=it},label={Text(tr("Mobile number","মোবাইল নম্বর"))},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(address,{address=it},label={Text(tr("Delivery address","ডেলিভারি ঠিকানা"))},modifier=Modifier.fillMaxWidth())
                    Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFFCE8F0))){Column(Modifier.padding(14.dp)){
                        Text("bKash",color=Color(0xFFB51E5D),fontWeight=FontWeight.ExtraBold)
                        Text(tr("Merchant checkout API must be connected on a secure server. This demo does not accept or verify payments.","নিরাপদ সার্ভারে মার্চেন্ট API যুক্ত করতে হবে। এই ডেমো পেমেন্ট গ্রহণ বা যাচাই করে না।"))
                    }}
                    Button(onClick={status=tr("Demo order saved locally. No payment has been taken.","ডেমো অর্ডার তৈরি হয়েছে। কোনো পেমেন্ট নেওয়া হয়নি।");checkoutOpen=false;cart.clear()},enabled=customer.isNotBlank()&&phone.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text(tr("Place Demo Order","ডেমো অর্ডার দিন"))}
                    TextButton(onClick={checkoutOpen=false}){Text(tr("Back","ফিরে যান"))}
                }
                cartOpen->Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)){
                    Text(tr("Shopping Cart","শপিং কার্ট"),style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
                    LazyColumn(Modifier.weight(1f)){items(cart.toList()){line->
                        ListItem(headlineContent={Text(line.product.name)},supportingContent={Text("৳${line.product.price} × ${line.qty}")},trailingContent={
                            Row{IconButton(onClick={val i=cart.indexOfFirst{it.product.id==line.product.id};if(i>=0){if(cart[i].qty>1)cart[i]=cart[i].copy(qty=cart[i].qty-1)else cart.removeAt(i)}}){Icon(Icons.Default.Remove,null)}
                                IconButton(onClick={val i=cart.indexOfFirst{it.product.id==line.product.id};if(i>=0)cart[i]=cart[i].copy(qty=cart[i].qty+1)}){Icon(Icons.Default.Add,null)}}
                        });HorizontalDivider()
                    }}
                    Text("${tr("Total","মোট")}: ৳$total",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
                    Button(onClick={checkoutOpen=true},enabled=cart.isNotEmpty(),modifier=Modifier.fillMaxWidth()){Text(tr("Checkout","চেকআউট"))}
                }
                admin->Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)){
                    Text(tr("Admin Panel","অ্যাডমিন প্যানেল"),style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
                    Text(tr("Add products and set customer-visible prices.","পণ্য যোগ করুন এবং কাস্টমারের জন্য দাম দিন।"))
                    OutlinedTextField(newName,{newName=it},label={Text("Product / Service name")},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(newBn,{newBn=it},label={Text("বাংলা নাম")},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(newPrice,{newPrice=it},label={Text("Price (BDT ৳)")},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
                    OutlinedTextField(newCat,{newCat=it},label={Text("Category: CCTV / Computer / Networking")},modifier=Modifier.fillMaxWidth())
                    Button(onClick={val p=newPrice.toIntOrNull();if(newName.isNotBlank()&&p!=null){products.add(Product((products.maxOfOrNull{it.id}?:0)+1,newName,newBn.ifBlank{newName},newCat,p,""));newName="";newBn="";newPrice=""}},modifier=Modifier.fillMaxWidth()){Text(tr("Add Product / Service","পণ্য / সার্ভিস যোগ করুন"))}
                    LazyColumn{items(products.toList()){p->ListItem(headlineContent={Text(p.name)},supportingContent={Text("${p.category} • ৳${p.price}")},trailingContent={IconButton(onClick={products.remove(p)}){Icon(Icons.Default.Delete,null)}})}}
                    Text(tr("Demo only: local catalogue. For customers on other phones, connect a shared database and secure admin login.","শুধু ডেমো: পণ্য এই ফোনে থাকে। অন্য কাস্টমারদের দেখাতে ডেটাবেস ও নিরাপদ অ্যাডমিন লগইন লাগবে।"),style=MaterialTheme.typography.bodySmall)
                }
                else->Column(Modifier.fillMaxSize().padding(padding)){
                    Column(Modifier.fillMaxWidth().background(navy).padding(18.dp)){
                        Text(tr("SMART SECURITY • BETTER CONNECTION","স্মার্ট নিরাপত্তা • উন্নত সংযোগ"),color=Color(0xFFFFD54F),style=MaterialTheme.typography.labelLarge)
                        Text(tr("Technology solutions you can trust","বিশ্বস্ত প্রযুক্তি সেবা"),color=Color.White,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
                        Text("CCTV • Computer • Networking",color=Color.White)
                        Button(onClick={bookingOpen=true},modifier=Modifier.padding(top=8.dp)){Text(tr("Book a Service","সার্ভিস বুক করুন"))}
                    }
                    OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth().padding(12.dp),placeholder={Text(tr("Search products or services","পণ্য বা সার্ভিস খুঁজুন"))},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true)
                    Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        listOf("All","CCTV","Computer","Networking").forEach{c->FilterChip(selected=category==c,onClick={category=c},label={Text(if(english)c else when(c){"All"->"সব";"CCTV"->"সিসিটিভি";"Computer"->"কম্পিউটার";else->"নেটওয়ার্ক"})})}
                    }
                    LazyColumn(Modifier.weight(1f).padding(horizontal=12.dp)){
                        items(products.filter{(category=="All"||it.category==category)&&(it.name.contains(query,true)||it.bn.contains(query))}){p->
                            Card(Modifier.fillMaxWidth().padding(vertical=5.dp),shape=RoundedCornerShape(14.dp)){
                                Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
                                    Box(Modifier.size(62.dp).background(Color(0xFFE8EEFF),RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){
                                        Icon(when(p.category){"CCTV"->Icons.Default.Videocam;"Computer"->Icons.Default.Computer;else->Icons.Default.Router},null,tint=purple,modifier=Modifier.size(34.dp))
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)){
                                        Text(if(english)p.name else p.bn,fontWeight=FontWeight.Bold)
                                        Text(p.category,color=Color.Gray,style=MaterialTheme.typography.bodySmall)
                                        Text("৳${p.price}",color=purple,fontWeight=FontWeight.ExtraBold,style=MaterialTheme.typography.titleMedium)
                                    }
                                    Button(onClick={val i=cart.indexOfFirst{it.product.id==p.id};if(i>=0)cart[i]=cart[i].copy(qty=cart[i].qty+1)else cart.add(CartItem(p,1))}){Text(tr("Add","যোগ"))}
                                }
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth().background(Color.White).padding(12.dp)){
                        Text("Call: 01575666901  •  Email: sirajtanvir25@gmail.com",style=MaterialTheme.typography.bodySmall)
                        TextButton(onClick={bookingOpen=true}){Text(tr("Book installation / repair service","ইনস্টলেশন / মেরামত বুক করুন"))}
                        if(status.isNotBlank())Text(status,color=purple,style=MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
