# Regras do R8 para o Kaelo.
# Room, Hilt, Navigation e kotlinx.serialization já trazem as próprias regras nas bibliotecas.

# Mantém nome de arquivo e linha nos relatórios de erro, para conseguir ler um stack trace
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Rotas tipadas da navegação são serializadas pelo nome da classe
-keepattributes *Annotation*, InnerClasses
-keep @kotlinx.serialization.Serializable class com.mobile.kaelo.** { *; }
