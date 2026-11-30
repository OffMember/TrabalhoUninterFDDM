package br.com.novameridiana

import android.content.Context

class HeroStore(context: Context) {
    private val preferences = context.getSharedPreferences("nova_meridiana", Context.MODE_PRIVATE)
    fun load(): Hero? = HeroCodec.decode(preferences.getString("hero_v2", null))
    fun save(hero: Hero): Boolean = preferences.edit().putString("hero_v2", HeroCodec.encode(hero)).commit()
    fun clear(): Boolean = preferences.edit().remove("hero_v2").commit()
}
